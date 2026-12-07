package view.dgx;

import interface_adapter.check_eligibility.CourseEligibilityView;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import view.CourseFocus;
import view.eligibility.StatusBadge;
import view.eligibility.WarningList;

/** A compact display tile for one planned course. */
public final class CourseBox extends JPanel {
    private static final Color BORDER = new Color(0xD9D9D9);
    private static final Color ACTIVE = new Color(0x2675BF);

    private final UUID plannedCourseId;
    private final String courseCode;
    private final JLabel label;
    private final CourseFocus focus;
    private Color colour = BORDER;
    private boolean active;

    /** Creates a course box. */
    public CourseBox(UUID plannedCourseId, String courseCode, String sourceSeason, int sourceYear,
            TransferHandler dropHandler, Consumer<Boolean> dragStateChanged, CourseFocus focus) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.plannedCourseId = plannedCourseId;
        this.courseCode = courseCode;
        this.focus = focus;
        label = new JLabel(courseCode);
        label.setForeground(UIManager.getColor("Label.foreground"));
        label.setFont(label.getFont().deriveFont(java.awt.Font.PLAIN, 14f));
        add(label);
        setOpaque(true);
        setBackground(UIManager.getColor("Panel.background"));
        updateBorder();
        setAlignmentY(Component.CENTER_ALIGNMENT);
        setTransferHandler(dropHandler);
        if (!courseCode.isEmpty()) {
            setTransferHandler(new TransferHandler() {
                @Override
                public boolean canImport(TransferSupport support) {
                    return dropHandler.canImport(support);
                }

                @Override
                public boolean importData(TransferSupport support) {
                    return dropHandler.importData(support);
                }

                @Override
                protected java.awt.datatransfer.Transferable createTransferable(JComponent component) {
                    return new StringSelection("MOVE|" + sourceYear + "|" + sourceSeason + "|" + courseCode);
                }

                @Override
                public int getSourceActions(JComponent component) {
                    return COPY_OR_MOVE;
                }

                @Override
                protected void exportDone(JComponent source, java.awt.datatransfer.Transferable data, int action) {
                    dragStateChanged.accept(false);
                }
            });

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    focus.hover(courseCode);
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    Point point = SwingUtilities.convertPoint(event.getComponent(), event.getPoint(), CourseBox.this);
                    if (!contains(point)) {
                        focus.unhover();
                    }
                }

                @Override
                public void mousePressed(MouseEvent event) {
                    focus.activate(CourseBox.this, plannedCourseId, courseCode, () -> setActive(false));
                    setActive(true);
                    dragStateChanged.accept(true);
                    getTransferHandler().exportAsDrag(CourseBox.this, event, TransferHandler.COPY);
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    dragStateChanged.accept(false);
                }
            };
            addMouseListener(mouse);
            label.addMouseListener(mouse);
        }
    }

    UUID getPlannedCourseId() {
        return plannedCourseId;
    }

    boolean isActive() {
        return active;
    }

    void reattach() {
        focus.reattach(this, () -> setActive(false));
        setActive(true);
    }

    void showEligibility(Optional<CourseEligibilityView> result) {
        colour = result.map(CourseBox::colourFor).orElse(BORDER);
        updateBorder();
        String tooltip = colour.equals(BORDER) ? null : result.map(CourseBox::tooltipFor).orElse(null);
        setToolTipText(tooltip);
        label.setToolTipText(tooltip);
    }

    private void setActive(boolean active) {
        this.active = active;
        updateBorder();
    }

    private void updateBorder() {
        if (active) {
            setBorder(border(colour.equals(BORDER) ? ACTIVE : colour, 3));
        } else {
            setBorder(border(colour, colour.equals(BORDER) ? 1 : 2));
        }
    }

    private static String tooltipFor(CourseEligibilityView result) {
        List<String> warnings = result.getWarnings()
                                        .stream()
                                        .filter(w -> !w.equalsIgnoreCase(result.getSummary())
                                                && result.getRequirements().stream().noneMatch(w::equalsIgnoreCase))
                                        .collect(Collectors.toList());
        return WarningList.tooltip(result.getHeadline(), result.getRequirements(), warnings);
    }

    private static Color colourFor(CourseEligibilityView result) {
        if (result.getStatus().equals("not met")) {
            return StatusBadge.colourFor("not met");
        }
        if (result.getStatus().equals("review") || !result.getWarnings().isEmpty()) {
            return StatusBadge.colourFor("review");
        }
        return BORDER;
    }

    private static Border border(Color colour, int thickness) {
        return BorderFactory.createCompoundBorder(new LineBorder(colour, thickness, true),
                new EmptyBorder(3 - thickness, 6 - thickness, 3 - thickness, 6 - thickness));
    }
}
