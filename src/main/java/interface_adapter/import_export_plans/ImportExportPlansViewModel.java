package interface_adapter.import_export_plans;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

public class ImportExportPlansViewModel {
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private ImportExportPlansState state = new ImportExportPlansState();

    public ImportExportPlansState getState() {
        return state;
    }

    public void setState(ImportExportPlansState newState) {
        ImportExportPlansState oldState = this.state;
        this.state = Objects.requireNonNull(newState, "newState");
        support.firePropertyChange(STATE_PROPERTY, oldState, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
