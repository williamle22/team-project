package view.dgx;

import interface_adapter.check_eligibility.EligibilityState;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerTerm;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import view.CourseFocus;
import view.ScrollSettings;
import view.eligibility.EligibilityView;

/** Term heading, fixed-height scroll list, and course-removal drop target. */
final class TermSectionPanel extends JPanel {
    private static final int INITIAL_TERM_LIST_HEIGHT = 280;
    private static final String HEADER_CARD = "header";
    private static final String REMOVE_CARD = "remove";

    private final UUID planId;
    private final PlanController planController;
    private final EligibilityView eligibility;
    private final CourseFocus focus;
    private final List<TermRowPanel> rows = new ArrayList<>();
    private UnderlinedPanel columnHeader;
    private final JPanel termsPanel = new JPanel();
    private final JPanel removeDropZone = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 5));
    private final JPanel termsSection = new JPanel(new BorderLayout());
    private JPanel termsTop;
    private CardLayout termsTopLayout;
    private JScrollPane termsScrollPane;
    private int headingHeight;

    TermSectionPanel(UUID planId, PlanController planController, EligibilityView eligibility, CourseFocus focus) {
        super(new BorderLayout());
        this.planId = planId;
        this.planController = planController;
        this.eligibility = eligibility;
        this.focus = focus;
        setOpaque(false);

        termsPanel.setLayout(new BoxLayout(termsPanel, BoxLayout.Y_AXIS));
        termsPanel.setBorder(new EmptyBorder(4, 4, 4, 4));

        termsTopLayout = new CardLayout();
        termsTop = new JPanel(termsTopLayout);
        columnHeader = columnHeader();
        termsTop.add(columnHeader, HEADER_CARD);
        JLabel removeHint = new JLabel("--- Drop here to remove course ---");
        removeHint.setForeground(UIManager.getColor("Label.disabledForeground"));
        removeHint.setFont(removeHint.getFont().deriveFont(13f));
        removeDropZone.add(removeHint);
        removeDropZone.setOpaque(false);
        removeDropZone.setBorder(BorderFactory.createLineBorder(new Color(0xC9CDD3)));
        removeDropZone.setPreferredSize(new Dimension(700, columnHeader.getPreferredSize().height));
        removeDropZone.setTransferHandler(createRemoveCourseDropHandler());
        removeHint.setTransferHandler(removeDropZone.getTransferHandler());
        termsTop.add(removeDropZone, REMOVE_CARD);
        termsTopLayout.show(termsTop, HEADER_CARD);
        headingHeight = termsTop.getPreferredSize().height;
        termsSection.add(termsTop, BorderLayout.NORTH);

        termsScrollPane = new JScrollPane(termsPanel);
        termsScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        termsScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        termsScrollPane.getVerticalScrollBar().setUnitIncrement(ScrollSettings.UNIT_INCREMENT);
        termsSection.add(termsScrollPane, BorderLayout.CENTER);
        add(termsSection, BorderLayout.CENTER);
        setSectionHeight(headingHeight + INITIAL_TERM_LIST_HEIGHT);
    }

    void setMaximumViewportHeight(int viewportHeight) {
        setSectionHeight(Math.max(headingHeight + 1, viewportHeight / 2));
    }

    private void setSectionHeight(int sectionHeight) {
        int listHeight = Math.max(1, sectionHeight - headingHeight);
        termsScrollPane.setPreferredSize(new Dimension(700, listHeight));
        termsScrollPane.setMinimumSize(new Dimension(0, listHeight));
        termsScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, listHeight));
        termsSection.setPreferredSize(new Dimension(700, sectionHeight));
        termsSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, sectionHeight));
        setPreferredSize(new Dimension(700, sectionHeight));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, sectionHeight));
        revalidate();
    }

    void setTerms(List<PlannerTerm> terms) {
        termsPanel.removeAll();
        rows.clear();
        for (PlannerTerm term : terms) {
            TermRowPanel row = new TermRowPanel(planId, term, planController, this::setCourseDragActive, focus);
            rows.add(row);
            termsPanel.add(row);
        }
        rows.stream()
                .flatMap(row -> row.getCourseBoxes().stream())
                .filter(box -> focus.isActive(box.getPlannedCourseId()))
                .findFirst()
                .ifPresent(CourseBox::reattach);
        if (terms.isEmpty()) {
            JPanel emptyState = new JPanel(new GridBagLayout());
            emptyState.setOpaque(false);
            emptyState.add(new JLabel("No terms in this plan."));
            emptyState.setPreferredSize(new Dimension(0, 54));
            emptyState.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            emptyState.setAlignmentX(Component.LEFT_ALIGNMENT);
            termsPanel.add(emptyState);
        }
        showEligibility();
        termsPanel.revalidate();
        termsPanel.repaint();
    }

    void showEligibility() {
        EligibilityState state = eligibility.getState();
        if (!planId.equals(state.getPlanId())) {
            state = new EligibilityState();
        }
        columnHeader.setWarnings(state.getPlanWarnings());
        for (TermRowPanel row : rows) {
            row.showEligibility(state);
        }
        repaint();
    }

    List<TermRowPanel> getRows() {
        return rows;
    }

    UnderlinedPanel getColumnHeader() {
        return columnHeader;
    }

    private void setCourseDragActive(boolean active) {
        termsTopLayout.show(termsTop, active ? REMOVE_CARD : HEADER_CARD);
        termsSection.revalidate();
        termsSection.repaint();
    }

    private TransferHandler createRemoveCourseDropHandler() {
        return new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                String[] move = movePayload(support);
                if (move == null) {
                    return false;
                }
                if (support.isDrop()) {
                    support.setDropAction(MOVE);
                }
                return true;
            }

            @Override
            public boolean importData(TransferSupport support) {
                String[] move = movePayload(support);
                if (move == null) {
                    return false;
                }
                try {
                    planController.removeCourse(planId, move[3], move[2], Integer.parseInt(move[1]));
                    return true;
                } catch (IllegalArgumentException e) {
                    return false;
                }
            }

            private String[] movePayload(TransferSupport support) {
                if (!support.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    return null;
                }
                try {
                    String payload =
                            ((String) support.getTransferable().getTransferData(DataFlavor.stringFlavor)).trim();
                    String[] parts = payload.split("\\|", 4);
                    if (parts.length != 4 || !parts[0].equals("MOVE") || parts[3].isBlank()) {
                        return null;
                    }
                    Integer.parseInt(parts[1]);
                    return parts;
                } catch (UnsupportedFlavorException | IOException | IllegalArgumentException e) {
                    return null;
                }
            }
        };
    }

    private UnderlinedPanel columnHeader() {
        UnderlinedPanel header = new UnderlinedPanel(new BorderLayout(8, 0), 4, 8, 5);
        header.setOpaque(false);
        JLabel semester = new JLabel("SEMESTER");
        JLabel courses = new JLabel("COURSES");
        Color heading = UIManager.getColor("Label.disabledForeground");
        semester.setForeground(heading);
        courses.setForeground(heading);
        semester.setFont(semester.getFont().deriveFont(Font.BOLD, 15f));
        courses.setFont(courses.getFont().deriveFont(Font.BOLD, 15f));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(250, 30));
        left.add(semester, BorderLayout.CENTER);
        header.add(left, BorderLayout.WEST);
        header.add(courses, BorderLayout.CENTER);
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(30, 1));
        header.add(spacer, BorderLayout.EAST);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return header;
    }
}
