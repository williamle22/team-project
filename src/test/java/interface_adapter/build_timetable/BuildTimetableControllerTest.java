package interface_adapter.build_timetable;

import org.junit.jupiter.api.Test;
import use_case.build_timetable.BuildTimetableInputData;
import use_case.build_timetable.BuildTimetableOutputBoundary;
import use_case.build_timetable.BuildTimetableOutputData;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildTimetableControllerTest {
    private static final UUID PLAN = UUID.randomUUID();
    private static final UUID COURSE = UUID.randomUUID();

    private static final class FailRecorder implements BuildTimetableOutputBoundary {
        final CompletableFuture<String> failMessage = new CompletableFuture<>();

        @Override
        public void prepareLoadingView() {
        }

        @Override
        public void prepareSuccessView(BuildTimetableOutputData data) {
        }

        @Override
        public void prepareFailView(String message) {
            failMessage.complete(message);
        }
    }

    @Test
    void openShowsPlan() throws Exception {
        CompletableFuture<BuildTimetableInputData> input = new CompletableFuture<>();

        new BuildTimetableController(input::complete, new FailRecorder()).open(PLAN);

        assertEquals(BuildTimetableInputData.show(PLAN), input.get(5, TimeUnit.SECONDS));
    }

    @Test
    void choosePassesChoice() throws Exception {
        CompletableFuture<BuildTimetableInputData> input = new CompletableFuture<>();

        new BuildTimetableController(input::complete, new FailRecorder()).choose(PLAN, COURSE, "TUT", null);

        assertEquals(BuildTimetableInputData.choose(PLAN, COURSE, "TUT", null), input.get(5, TimeUnit.SECONDS));
    }

    @Test
    void runsInteractorOnAnotherThread() throws Exception {
        CompletableFuture<Thread> ranOn = new CompletableFuture<>();

        new BuildTimetableController(i -> ranOn.complete(Thread.currentThread()), new FailRecorder()).open(PLAN);

        assertNotSame(Thread.currentThread(), ranOn.get(5, TimeUnit.SECONDS));
    }

    @Test
    void unexpectedErrorShowsFailView() throws Exception {
        FailRecorder presenter = new FailRecorder();
        PrintStream originalErr = System.err;
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setErr(new PrintStream(err));
        try {
            new BuildTimetableController(i -> {
                throw new IllegalStateException("bug in timetable");
            }, presenter).open(PLAN);
            assertEquals("Something went wrong building the timetable.",
                    presenter.failMessage.get(5, TimeUnit.SECONDS));
        } finally {
            System.setErr(originalErr);
        }
        assertTrue(err.toString().contains("IllegalStateException: bug in timetable"));
    }
}
