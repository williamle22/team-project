package view.dgx;

import interface_adapter.check_eligibility.EligibilityState;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerCourse;
import interface_adapter.dgx.PlannerTerm;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import view.CourseFocus;
import view.WrapPanel;

/** A single academic-term drop target with its planned courses. */
public final class TermRowPanel extends UnderlinedPanel {
    private static final int ROW_HEIGHT = 54;

    private final String label;
    private final List<CourseBox> boxes = new ArrayList<>();

    /** Creates a term row panel. */
    public TermRowPanel(UUID planId, PlannerTerm term, PlanController controller, Consumer<Boolean> dragStateChanged,
            CourseFocus focus) {
        super(new BorderLayout(0, 0), 6, 8, 6);
        label = term.getLabel();
        setOpaque(false);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(250, 34));
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel(term.getLabel());
        title.setForeground(UIManager.getColor("Label.foreground"));
        title.setFont(title.getFont().deriveFont(Font.PLAIN, 17f));
        titleRow.add(title);
        header.add(titleRow, BorderLayout.CENTER);

        JButton removeButton = new JButton("×");
        removeButton.setToolTipText("Remove " + term.getLabel());
        removeButton.getAccessibleContext().setAccessibleName("Remove " + term.getLabel());
        removeButton.setFocusable(false);
        removeButton.setBorderPainted(false);
        removeButton.setContentAreaFilled(false);
        removeButton.setMargin(new Insets(0, 3, 0, 3));
        removeButton.setForeground(UIManager.getColor("Label.disabledForeground"));
        removeButton.setFont(removeButton.getFont().deriveFont(20f));
        removeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeButton.addActionListener(e -> controller.removeTerm(planId, term.getSeason(), term.getYear()));
        row.add(header, BorderLayout.WEST);
        row.add(removeButton, BorderLayout.EAST);

        TransferHandler dropHandler = createDropHandler(planId, term, controller);
        setTransferHandler(dropHandler);
        JPanel courses = new WrapPanel(6, 2);
        courses.setOpaque(false);
        courses.setTransferHandler(dropHandler);
        if (term.getCourses().isEmpty()) {
            Dimension courseBoxSize =
                    new CourseBox(null, "", term.getSeason(), term.getYear(), dropHandler, dragStateChanged, focus)
                            .getPreferredSize();
            courses.add(Box.createRigidArea(new Dimension(1, courseBoxSize.height)));
        }
        for (PlannerCourse course : term.getCourses()) {
            CourseBox box = new CourseBox(course.getPlannedCourseId(), course.getCode(), term.getSeason(),
                    term.getYear(), dropHandler, dragStateChanged, focus);
            boxes.add(box);
            courses.add(box);
        }
        row.add(courses, BorderLayout.CENTER);
        add(row, BorderLayout.CENTER);
    }

    void showEligibility(EligibilityState state) {
        setWarnings(state.getTermWarnings().getOrDefault(label, List.of()));
        for (CourseBox box : boxes) {
            box.showEligibility(Optional.ofNullable(state.getCourses().get(box.getPlannedCourseId())));
        }
    }

    List<CourseBox> getCourseBoxes() {
        return boxes;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(0, Math.max(ROW_HEIGHT, super.getPreferredSize().height));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private TransferHandler createDropHandler(UUID planId, PlannerTerm term, PlanController controller) {
        return new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                boolean accepts = support.isDataFlavorSupported(DataFlavor.stringFlavor);
                if (accepts && support.isDrop()) {
                    support.setDropAction(COPY);
                }
                return accepts;
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    Transferable transferable = support.getTransferable();
                    String payload = ((String) transferable.getTransferData(DataFlavor.stringFlavor)).trim();
                    if (payload.startsWith("MOVE|")) {
                        String[] parts = payload.split("\\|", 4);
                        if (parts.length != 4 || parts[3].isBlank()) {
                            return false;
                        }
                        if (Integer.parseInt(parts[1]) == term.getYear() && parts[2].equals(term.getSeason())) {
                            return false;
                        }
                        controller.moveCourse(planId, parts[3], Integer.parseInt(parts[1]), parts[2], term.getYear(),
                                term.getSeason());
                        return true;
                    }
                    String courseCode = payload;
                    if (courseCode.isEmpty()) {
                        return false;
                    }
                    controller.addCourse(planId, courseCode, term.getYear(), term.getSeason());
                    return true;
                } catch (IllegalArgumentException | UnsupportedFlavorException | IOException e) {
                    return false;
                }
            }
        };
    }
}
