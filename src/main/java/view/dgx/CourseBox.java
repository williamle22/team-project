package view.dgx;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/** A compact display tile for one planned course. */
public final class CourseBox extends JPanel {
    /** Creates a course box. */
    public CourseBox(String courseCode, String sourceSeason, int sourceYear, TransferHandler dropHandler,
            Consumer<Boolean> dragStateChanged) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel label = new JLabel(courseCode);
        label.setForeground(UIManager.getColor("Label.foreground"));
        label.setFont(label.getFont().deriveFont(java.awt.Font.PLAIN, 14f));
        add(label);
        setOpaque(true);
        setBackground(UIManager.getColor("Panel.background"));
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xD9D9D9), 1, true), new EmptyBorder(2, 5, 2, 5)));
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
}
