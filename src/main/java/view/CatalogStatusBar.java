package view;

import interface_adapter.sync_catalog.SyncCatalogController;
import interface_adapter.sync_catalog.SyncCatalogState;
import interface_adapter.sync_catalog.SyncCatalogState.Severity;
import interface_adapter.sync_catalog.SyncCatalogViewModel;
import java.awt.Color;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * The bar along the bottom of the main window that shows UC1's progress and result. Its Retry button runs the
 * sync again. It redraws on the event dispatch thread, even when an event arrives from a background thread.
 */
public final class CatalogStatusBar extends JPanel implements PropertyChangeListener {
    private static final Color WARNING_COLOUR = new Color(0xB26A00);
    private static final Color ERROR_COLOUR = new Color(0xC62828);

    private final JLabel message = new JLabel();
    private final JProgressBar progress = new JProgressBar();
    private final JButton retry = new JButton("Retry");

    /** Creates a status bar that shows {@code viewModel}'s current state and listens for changes. */
    public CatalogStatusBar(SyncCatalogViewModel viewModel, SyncCatalogController controller) {
        super(new FlowLayout(FlowLayout.LEFT));
        progress.setIndeterminate(true);
        retry.addActionListener(e -> controller.execute());
        add(message);
        add(progress);
        add(retry);
        viewModel.addPropertyChangeListener(this);
        redraw(viewModel.getState());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        redraw((SyncCatalogState) evt.getNewValue());
    }

    private void redraw(SyncCatalogState state) {
        message.setText(state.getMessage());
        message.setForeground(colourFor(state.getSeverity()));
        progress.setVisible(state.isLoading());
        retry.setVisible(state.isRetryAvailable());
    }

    private static Color colourFor(Severity severity) {
        switch (severity) {
            case WARNING:
                return WARNING_COLOUR;
            case ERROR:
                return ERROR_COLOUR;
            default:
                return UIManager.getColor("Label.foreground");
        }
    }
}
