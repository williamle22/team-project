package interface_adapter.record_grades;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class GradesViewModel {
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private GradesState state = new GradesState();

    public GradesState getState() {
        return state;
    }

    public void setState(GradesState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
