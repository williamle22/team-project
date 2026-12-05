package interface_adapter.search_programs;

import interface_adapter.ViewModel;

/** The view model for the program picker. */
public final class SearchProgramsViewModel extends ViewModel<SearchProgramsState> {
    /** Creates a view model with an empty state. */
    public SearchProgramsViewModel() {
        super("search programs");
        setState(new SearchProgramsState());
    }
}
