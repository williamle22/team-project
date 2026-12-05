package interface_adapter.build_timetable;

import interface_adapter.ViewModel;

/** The view model for the timetable view. */
public final class TimetableViewModel extends ViewModel<TimetableState> {
    /** Creates a view model with an empty state. */
    public TimetableViewModel() {
        super("timetable");
        setState(new TimetableState());
    }
}
