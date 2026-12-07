package app;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Starts the app: installs the FlatLaf look and feel, opens the main window, and syncs the catalog. */
public final class Main {
    /** Installs FlatLaf, then opens the main window and starts the catalog sync on the Swing event thread. */
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            AppBuilder builder = new AppBuilder()
                .addCatalogSync()
                .addSearch()
                .addCourseDetails()
                    .addCourseEvals()
                .addDgxPane();
                .addGrades()
                .addDgxPane()
                .addImportExport();
            JFrame frame = builder.build();
            frame.setVisible(true);
            builder.startCatalogSync();
        });
    }
}
