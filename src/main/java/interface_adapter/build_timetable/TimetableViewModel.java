package interface_adapter.build_timetable;

import interface_adapter.ViewModel;

public final class TimetableViewModel extends ViewModel<TimetableState> {
    public TimetableViewModel() {
        super("timetable");
        setState(new TimetableState());
    }
}
