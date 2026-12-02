package view.dgx;

import interface_adapter.dgx.AddCourseToPlanController;
import interface_adapter.dgx.PlannerTerm;
import interface_adapter.dgx.RemoveTermController;
import entity.term.Season;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.UUID;

/** A single academic-term drop target with its planned courses. */
public final class TermPanel extends JPanel {
    public TermPanel(UUID planId, PlannerTerm term, AddCourseToPlanController controller,
                     RemoveTermController removeTermController) {
        super(new BorderLayout(8, 4));
        setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(0xD6DDE2)),
                new EmptyBorder(4, 6, 5, 6)));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        JLabel title = new JLabel(term.getLabel());
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        header.add(title);

        // TODO: style this a little better
        JButton removeButton = new JButton("×");
        removeButton.setToolTipText("Remove " + term.getLabel());
        removeButton.getAccessibleContext().setAccessibleName("Remove " + term.getLabel());
        removeButton.setFocusable(false);
        removeButton.setBorderPainted(false);
        removeButton.setContentAreaFilled(false);
        removeButton.setMargin(new Insets(0, 3, 0, 3));
        removeButton.setFont(removeButton.getFont().deriveFont(15f));
        removeButton.addActionListener(e -> removeTermController.execute(planId,
                Season.valueOf(term.getSeason()), term.getYear()));
        header.add(removeButton);
        add(header, BorderLayout.NORTH);

        TransferHandler dropHandler = createDropHandler(planId, term, controller);
        setTransferHandler(dropHandler);
        JPanel courses = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        courses.setTransferHandler(dropHandler);
        if (term.getCourses().isEmpty()) {
            Dimension courseBoxSize = new CourseBox("", term.getSeason(), term.getYear(), dropHandler).getPreferredSize();
            courses.add(Box.createRigidArea(new Dimension(1, courseBoxSize.height)));
        }
        for (String course : term.getCourses()) {
            courses.add(new CourseBox(course, term.getSeason(), term.getYear(), dropHandler));
        }
        add(courses, BorderLayout.CENTER);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }

    private TransferHandler createDropHandler(UUID planId, PlannerTerm term, AddCourseToPlanController controller) {
        return new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.stringFlavor);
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
                        if (parts.length != 4 || parts[3].isBlank()) return false;
                        controller.move(planId, parts[3], Integer.parseInt(parts[1]), parts[2],
                                term.getYear(), term.getSeason());
                        return true;
                    }
                    String courseCode = payload;
                    if (courseCode.isEmpty()) {
                        return false;
                    }
                    controller.execute(planId, courseCode, term.getYear(), term.getSeason());
                    return true;
                } catch (IllegalArgumentException | UnsupportedFlavorException |
                         IOException e) {
                    return false;
                }
            }
        };
    }

}
