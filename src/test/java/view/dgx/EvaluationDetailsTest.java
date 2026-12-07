package view.dgx;

import interface_adapter.check_graduation.GraduationLineView;
import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.check_graduation.ProgramView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static view.dgx.GraduationViews.FOCUS;
import static view.dgx.GraduationViews.line;
import static view.dgx.GraduationViews.publish;
import static view.dgx.GraduationViews.state;
import static view.dgx.GraduationViews.texts;

class EvaluationDetailsTest {
    private static final GraduationLineView ENROLMENT = line("Enrolment", "Open enrolment.", "", "");
    private static final GraduationLineView ROW = line("Requirement 1", "CSC108H1, CSC148H1", "CSC108H1", "CSC148H1");

    private final GraduationViewModel viewModel = new GraduationViewModel();

    private static ProgramView program(GraduationLineView completion) {
        return new ProgramView("ASMAJ1689", "CS Major", "met", ENROLMENT, completion, List.of("program note"));
    }

    @Test
    void startsCollapsed() {
        assertFalse(EvaluationDetails.forDegree(viewModel, FOCUS).isVisible());
    }

    @Test
    void degreeShowsRowsTheCombinationAndNotes() throws Exception {
        EvaluationDetails details = EvaluationDetails.forDegree(viewModel, FOCUS);

        publish(viewModel, state(List.of(line("Requirement 1", "20.0 credits", "", "",
                line("Requirement 2", "13.0 credits", "", ""))), List.of(), List.of(), List.of("degree note")));

        assertEquals(List.of("Requirement 1  20.0 credits", "Requirement 2  13.0 credits",
                "Programs  2 Majors  needs 2 Majors completed", "degree note"), texts(details));
    }

    @Test
    void linesShowWhatMeetsThem() {
        viewModel.setState(state(List.of(ROW, line("Requirement 2", "MAT137Y1", "", "")), List.of(), List.of(),
                List.of()));

        assertEquals(List.of("Requirement 1  CSC108H1, CSC148H1", "Met by: CSC108H1", "Would be met by: CSC148H1",
                "Requirement 2  MAT137Y1", "Programs  2 Majors  needs 2 Majors completed"),
                texts(EvaluationDetails.forDegree(viewModel, FOCUS)));
    }

    @Test
    void programShowsEnrolmentRowsAndNotes() {
        viewModel.setState(state(List.of(), List.of(program(line("Completion", "Completion requirements", "", "",
                ROW))), List.of(), List.of()));

        assertEquals(List.of("Enrolment", "Open enrolment.", "Requirement 1  CSC108H1, CSC148H1", "Met by: CSC108H1",
                "Would be met by: CSC148H1", "program note"),
                texts(EvaluationDetails.forProgram(viewModel, "ASMAJ1689", FOCUS)));
    }

    @Test
    void programWithoutRowsShowsItsCompletionLine() {
        viewModel.setState(state(List.of(), List.of(program(new GraduationLineView("Completion",
                "Completion requirements", "review", "no completion information", "", "", List.of()))), List.of(),
                List.of()));

        assertEquals(List.of("Enrolment", "Open enrolment.",
                "Completion  Completion requirements  no completion information", "program note"),
                texts(EvaluationDetails.forProgram(viewModel, "ASMAJ1689", FOCUS)));
    }

    @Test
    void multiLineTextBecomesACollapsibleNote() {
        viewModel.setState(state(List.of(line("Requirement 1", "First line\n- CSC108H1", "", "")), List.of(),
                List.of(), List.of()));

        EvaluationDetails details = EvaluationDetails.forDegree(viewModel, FOCUS);

        assertEquals(List.of("Requirement 1", "First line\nCSC108H1", "Programs  2 Majors  needs 2 Majors completed"),
                texts(details));
        assertEquals(1, GraduationViews.find(details, ExpandableNote.class).size());
    }

    @Test
    void explainsMissingResults() {
        GraduationState failed = new GraduationState();
        failed.setError("Choose a degree for this plan.");

        assertEquals(List.of("Not checked yet."), texts(EvaluationDetails.forDegree(viewModel, FOCUS)));
        viewModel.setState(state(List.of(), List.of(), List.of(), List.of()));
        assertEquals(List.of("Not checked yet."), texts(EvaluationDetails.forProgram(viewModel, "ASMAJ1689", FOCUS)));
        viewModel.setState(failed);
        assertEquals(List.of("Choose a degree for this plan."), texts(EvaluationDetails.forDegree(viewModel, FOCUS)));
    }
}
