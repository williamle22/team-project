package view.dgx;

import interface_adapter.check_graduation.GraduationLineView;
import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.check_graduation.ProgramView;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import view.CourseFocus;

final class GraduationViews {
    static final GraduationLineView COMBINATION =
            new GraduationLineView("Programs", "2 Majors", "not met", "needs 2 Majors completed", "", "", List.of());

    static final CourseFocus FOCUS = new CourseFocus(code -> {}, () -> {});

    private GraduationViews() {}

    static GraduationLineView line(String label, String text, String metBy, String wouldBeMetBy,
            GraduationLineView... children) {
        return new GraduationLineView(label, text, "met", "", metBy, wouldBeMetBy, List.of(children));
    }

    static GraduationState state(List<GraduationLineView> degreeRows, List<ProgramView> programs,
            List<String> warnings, List<String> degreeNotes) {
        GraduationState state = new GraduationState();
        state.setStatus("not met");
        state.setSummary("Not ready to graduate yet");
        state.setDegree(new GraduationLineView("Degree", "HBSc", "not met", "", "", "", degreeRows));
        state.setCombination(COMBINATION);
        state.setPrograms(programs);
        state.setWarnings(warnings);
        state.setDegreeNotes(degreeNotes);
        return state;
    }

    static void publish(GraduationViewModel viewModel, GraduationState state)
            throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            viewModel.setState(state);
            viewModel.firePropertyChanged();
        });
    }

    static List<String> texts(Container container) {
        List<String> texts = new ArrayList<>();
        for (Component child : container.getComponents()) {
            collect(child, texts);
        }
        return texts;
    }

    static <T> List<T> find(Component component, Class<T> type) {
        List<T> found = new ArrayList<>();
        if (type.isInstance(component)) {
            found.add(type.cast(component));
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                found.addAll(find(child, type));
            }
        }
        return found;
    }

    private static void collect(Component component, List<String> texts) {
        if (!component.isVisible()) {
            return;
        }
        if (component instanceof JTextComponent) {
            Document document = ((JTextComponent) component).getDocument();
            try {
                texts.add(document.getText(0, document.getLength()).strip());
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                collect(child, texts);
            }
        }
    }
}
