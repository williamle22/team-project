package view.dgx;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.datatransfer.StringSelection;
import java.awt.dnd.DragSource;

/** A compact display tile for one planned course. */
public final class CourseBox extends JPanel {
    public CourseBox(String courseCode, String sourceSeason, int sourceYear, TransferHandler dropHandler) {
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
                public int getSourceActions(JComponent component) { return COPY; }
            });

            // TODO: fix this
            if (DragSource.isDragImageSupported()) {
                getTransferHandler().setDragImage(null);
//                getTransferHandler().setDragImageOffset(new java.awt.Point(16, 16));
            }
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    getTransferHandler().exportAsDrag(CourseBox.this, event, TransferHandler.COPY);
                }
            });
            label.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    getTransferHandler().exportAsDrag(CourseBox.this, event, TransferHandler.COPY);
                }
            });
        }
    }

}
