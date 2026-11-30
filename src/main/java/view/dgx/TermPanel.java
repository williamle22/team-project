package view.dgx;

import interface_adapter.dgx.AcademicPlannerState.CourseRow;
import interface_adapter.dgx.AcademicPlannerState.TermRow;
import interface_adapter.dgx.AddCourseToPlanController;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.UUID;

/** A single academic-term drop target with its planned courses. */
public final class TermPanel extends JPanel {
    public TermPanel(UUID planId, TermRow term, AddCourseToPlanController controller) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 4));
        setBorder(new TitledBorder(term.getLabel()));

        TransferHandler dropHandler = createDropHandler(planId, term, controller);
        setTransferHandler(dropHandler);
        if (term.getCourses().isEmpty()) {
            Dimension courseBoxSize = new CourseBox("", dropHandler).getPreferredSize();
            add(Box.createRigidArea(new Dimension(1, courseBoxSize.height)));
        }
        for (CourseRow course : term.getCourses()) {
            add(new CourseBox(course.getCode(), dropHandler));
        }
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }

    private TransferHandler createDropHandler(UUID planId, TermRow term, AddCourseToPlanController controller) {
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
                    String courseCode = ((String) transferable.getTransferData(DataFlavor.stringFlavor)).trim();
                    if (courseCode.isEmpty()) {
                        return false;
                    }
                    controller.execute(planId, courseCode, term.getYear(), term.getSeason());
                    return true;
                } catch (UnsupportedOperationException | IllegalArgumentException | UnsupportedFlavorException |
                         IOException e) {
                    return false;
                }
            }
        };
    }

}
