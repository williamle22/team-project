package view.dgx;

import interface_adapter.check_eligibility.CourseEligibilityView;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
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
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import view.eligibility.StatusBadge;
import view.eligibility.WarningList;

/** A compact display tile for one planned course. */
public final class CourseBox extends JPanel {
    private static final Color BORDER = new Color(0xD9D9D9);

    private final UUID plannedCourseId;
    private final JLabel label;

    /** Creates a course box. */
    public CourseBox(UUID plannedCourseId, String courseCode, String sourceSeason, int sourceYear,
            TransferHandler dropHandler, Consumer<Boolean> dragStateChanged) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.plannedCourseId = plannedCourseId;
        label = new JLabel(courseCode);
        label.setForeground(UIManager.getColor("Label.foreground"));
        label.setFont(label.getFont().deriveFont(java.awt.Font.PLAIN, 14f));
        add(label);
        setOpaque(true);
        setBackground(UIManager.getColor("Panel.background"));
        setBorder(border(BORDER, 1));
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

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    dragStateChanged.accept(true);
                    getTransferHandler().exportAsDrag(CourseBox.this, event, TransferHandler.COPY);
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    dragStateChanged.accept(false);
                }
            });
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    dragStateChanged.accept(true);
                    getTransferHandler().exportAsDrag(CourseBox.this, event, TransferHandler.COPY);
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    dragStateChanged.accept(false);
                }
            });
        }
    }

    UUID getPlannedCourseId() {
        return plannedCourseId;
    }

    void showEligibility(Optional<CourseEligibilityView> result) {
        Color colour = result.map(CourseBox::colourFor).orElse(BORDER);
        setBorder(border(colour, colour.equals(BORDER) ? 1 : 2));
        String tooltip = result.map(CourseBox::tooltipFor).orElse(null);
        setToolTipText(tooltip);
        label.setToolTipText(tooltip);
    }

    private static String tooltipFor(CourseEligibilityView result) {
        List<String> warnings = result.getWarnings()
                                        .stream()
                                        .filter(w -> !w.equalsIgnoreCase(result.getSummary()))
                                        .collect(Collectors.toList());
        return WarningList.tooltip(result.getSummary(), warnings);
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
