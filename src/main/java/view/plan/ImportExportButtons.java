package view.plan;
// ask jonathan about this
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.import_export_plans.ImportExportPlansController;
import interface_adapter.import_export_plans.ImportExportPlansState;
import interface_adapter.import_export_plans.ImportExportPlansViewModel;
import java.awt.Component;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ImportExportButtons extends JPanel implements PropertyChangeListener {
    private static final String JSON_EXTENSION = ".json";
    private static final FileNameExtensionFilter PLAN_JSON_FILTER =
            new FileNameExtensionFilter("dgx plan (*.json)", "json");

    private final ImportExportPlansController controller;
    private final ImportExportPlansViewModel viewModel;
    private final Supplier<UUID> currentPlanIdSupplier;
    private final Supplier<String> currentPlanNameSupplier;
    private final JButton importButton;
    private final JButton exportButton;

    public ImportExportButtons(ImportExportPlansController controller,
                               ImportExportPlansViewModel viewModel,
                               AcademicPlannerViewModel plannerViewModel) {
        this(
                controller,
                viewModel,
                () -> plannerViewModel.getState() != null ? plannerViewModel.getState().getPlanId() : null,
                () -> plannerViewModel.getState() != null ? plannerViewModel.getState().getPlanName() : "plan"
        );
    }

    public ImportExportButtons(ImportExportPlansController controller,
                               ImportExportPlansViewModel viewModel,
                               Supplier<UUID> currentPlanIdSupplier,
                               Supplier<String> currentPlanNameSupplier) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        this.controller = Objects.requireNonNull(controller, "controller");
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
        this.currentPlanIdSupplier = Objects.requireNonNull(currentPlanIdSupplier, "currentPlanIdSupplier");
        this.currentPlanNameSupplier = Objects.requireNonNull(currentPlanNameSupplier, "currentPlanNameSupplier");

        this.importButton = new JButton("Import...");
        this.exportButton = new JButton("Export...");

        this.importButton.addActionListener(e -> handleImport());
        this.exportButton.addActionListener(e -> handleExport());

        add(importButton);
        add(exportButton);

        this.viewModel.addPropertyChangeListener(this);
    }

    private void handleImport() {
        JFileChooser chooser = createPlanChooser();
        if (chooser.showOpenDialog(resolveDialogParent()) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            if (selectedFile != null) {
                controller.importPlan(selectedFile);
            }
        }
    }

    private void handleExport() {
        UUID planId = currentPlanIdSupplier.get();
        if (planId == null) {
            JOptionPane.showMessageDialog(
                    resolveDialogParent(),
                    "No plan is currently open to export.",
                    "Export Plan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JFileChooser chooser = createPlanChooser();
        String defaultFileName = buildDefaultFileName(currentPlanNameSupplier.get());
        File dir = chooser.getCurrentDirectory();
        chooser.setSelectedFile(dir != null ? new File(dir, defaultFileName) : new File(defaultFileName));

        if (chooser.showSaveDialog(resolveDialogParent()) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File targetFile = ensureJsonExtension(chooser.getSelectedFile());
        if (targetFile == null) {
            return;
        }

        if (targetFile.exists()) {
            int confirm = JOptionPane.showConfirmDialog(
                    resolveDialogParent(),
                    "\"" + targetFile.getName() + "\" already exists. Overwrite it?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        controller.exportPlan(planId, targetFile);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        ImportExportPlansState state = viewModel.getState();
        if (state != null && state.getMessage() != null && !state.getMessage().isEmpty()) {
            JOptionPane.showMessageDialog(resolveDialogParent(), state.getMessage());
        }
    }

    private JFileChooser createPlanChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(PLAN_JSON_FILTER);
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser;
    }

    private String buildDefaultFileName(String planName) {
        String base = (planName == null || planName.isBlank()) ? "plan" : planName.trim();
        return base.replaceAll("[\\\\/:*?\"<>|]", "_") + JSON_EXTENSION;
    }

    private File ensureJsonExtension(File file) {
        if (file == null) {
            return null;
        }
        String name = file.getName();
        if (!name.toLowerCase().endsWith(JSON_EXTENSION)) {
            File parent = file.getParentFile();
            String withExt = name + JSON_EXTENSION;
            return parent != null ? new File(parent, withExt) : new File(withExt);
        }
        return file;
    }

    private Component resolveDialogParent() {
        return isShowing() ? this : null;
    }
}