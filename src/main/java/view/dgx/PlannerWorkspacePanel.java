package view.dgx;

import entity.degree.DegreeType;
import interface_adapter.manage_plans.PlanOption;
import interface_adapter.manage_plans.PlanSelectionController;
import interface_adapter.manage_plans.PlanSelectionState;
import interface_adapter.manage_plans.PlanSelectionViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.UUID;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JComponent;

/** Owns the plan selector and the active academic planner workspace. */
public final class PlannerWorkspacePanel extends JPanel implements PropertyChangeListener {
    private static final String CREATE_PLAN = "＋ Create new plan…";
    private static final String DUPLICATE_PLAN = "⧉ Duplicate existing plan…";

    private final PlanSelectionViewModel viewModel;
    private final PlanSelectionController controller;
    private final JComboBox<Object> planChoices = new JComboBox<>();
    private final JButton editPlan = new JButton("✎");
    private final JPanel content = new JPanel(new BorderLayout());
    private Consumer<UUID> planSelected = ignored -> {};
    private boolean updatingChoices;
    private final JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

    /** Creates a planner workspace panel. */
    public PlannerWorkspacePanel(PlanSelectionViewModel viewModel, PlanSelectionController controller) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        this.controller = controller;

        selector.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        selector.add(new JLabel("Plan:"));
        selector.add(planChoices);
        editPlan.setToolTipText("Rename or remove the selected plan");
        editPlan.setFocusable(false);
        editPlan.addActionListener(event -> showEditPlanDialog());
        selector.add(editPlan);
        planChoices.addActionListener(event -> selectionChanged());
        add(selector, BorderLayout.NORTH);
        content.add(new JLabel("Create or select a plan to start planning.", JLabel.CENTER), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(this);
        redraw(viewModel.getState());
    }

    public void setPlanSelectedAction(Consumer<UUID> action) {
        planSelected = action;
    }

    /** Adds a component to the plan selector row, after the edit button. */
    public void addToToolbar(JComponent component) {
        selector.add(component);
        selector.revalidate();
        selector.repaint();
    }

    /** Sets the planner workspace component. */
    public void setWorkspace(Component component) {
        content.removeAll();
        content.add(component, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(event));
            return;
        }
        PlanSelectionState state = (PlanSelectionState) event.getNewValue();
        redraw(state);
        if (!state.getMessage().isEmpty()) {
            JOptionPane.showMessageDialog(this, state.getMessage(), "Plans", JOptionPane.ERROR_MESSAGE);
        }
        if (state.getSelectedPlanId() != null) {
            planSelected.accept(state.getSelectedPlanId());
        } else {
            setWorkspace(new JLabel("Create or select a plan to start planning.", JLabel.CENTER));
        }
    }

    private void redraw(PlanSelectionState state) {
        updatingChoices = true;
        editPlan.setVisible(!state.getPlans().isEmpty());
        try {
            planChoices.removeAllItems();
            for (PlanOption option : state.getPlans()) {
                planChoices.addItem(option);
            }
            planChoices.addItem(CREATE_PLAN);
            if (!state.getPlans().isEmpty()) {
                planChoices.addItem(DUPLICATE_PLAN);
            }
            if (state.getSelectedPlanId() != null) {
                for (int i = 0; i < planChoices.getItemCount(); i++) {
                    Object item = planChoices.getItemAt(i);
                    if (item instanceof PlanOption && ((PlanOption) item).getId().equals(state.getSelectedPlanId())) {
                        planChoices.setSelectedIndex(i);
                        break;
                    }
                }
            } else {
                planChoices.setSelectedIndex(planChoices.getItemCount() - 1);
            }
        } finally {
            updatingChoices = false;
        }
    }

    private void selectionChanged() {
        if (updatingChoices) {
            return;
        }
        Object selected = planChoices.getSelectedItem();
        if (CREATE_PLAN.equals(selected)) {
            showCreatePlanDialog();
        } else if (DUPLICATE_PLAN.equals(selected)) {
            showDuplicatePlanDialog();
        } else if (selected instanceof PlanOption) {
            controller.select(((PlanOption) selected).getId());
        }
    }

    private void showCreatePlanDialog() {
        JTextField name = new JTextField("My Plan", 18);
        JComboBox<DegreeType> degree = new JComboBox<>(DegreeType.values());
        degree.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof DegreeType ? ((DegreeType) value).getTitle() : "");
                return this;
            }
        });
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Plan name:"));
        form.add(name);
        form.add(new JLabel("Degree type:"));
        form.add(degree);
        int result = JOptionPane.showConfirmDialog(
                this, form, "Create a plan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            controller.create(name.getText(), (DegreeType) degree.getSelectedItem());
        } else {
            redraw(viewModel.getState());
        }
    }

    private void showDuplicatePlanDialog() {
        PlanSelectionState state = viewModel.getState();
        if (state.getPlans().isEmpty()) {
            redraw(state);
            return;
        }
        JComboBox<PlanOption> source = new JComboBox<>(state.getPlans().toArray(new PlanOption[0]));
        for (int i = 0; i < source.getItemCount(); i++) {
            if (source.getItemAt(i).getId().equals(state.getSelectedPlanId())) {
                source.setSelectedIndex(i);
                break;
            }
        }
        PlanOption selectedSource = (PlanOption) source.getSelectedItem();
        JTextField name = new JTextField("Copy of " + selectedSource.getName(), 18);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Plan to copy:"));
        form.add(source);
        form.add(new JLabel("New plan name:"));
        form.add(name);
        int result = JOptionPane.showConfirmDialog(
                this, form, "Duplicate a plan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            PlanOption selected = (PlanOption) source.getSelectedItem();
            if (selected != null) {
                controller.duplicate(selected.getId(), name.getText());
            }
        } else {
            redraw(state);
        }
    }

    private void showEditPlanDialog() {
        PlanSelectionState state = viewModel.getState();
        UUID selectedPlanId = state.getSelectedPlanId();
        if (selectedPlanId == null) {
            JOptionPane.showMessageDialog(
                    this, "Create or select a plan first.", "Edit plan", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        PlanOption selectedPlan =
                state.getPlans().stream().filter(plan -> plan.getId().equals(selectedPlanId)).findFirst().orElse(null);
        if (selectedPlan == null) {
            return;
        }

        JTextField name = new JTextField(selectedPlan.getName(), 20);
        JPanel form = new JPanel(new GridLayout(1, 2, 8, 8));
        form.add(new JLabel("Plan name:"));
        form.add(name);
        Object[] actions = {"Save name", "Remove plan", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, form, "Edit plan", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, actions, actions[0]);
        if (choice == 0) {
            controller.rename(selectedPlanId, name.getText());
        } else if (choice == 1) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Remove \"" + selectedPlan.getName() + "\"? This cannot be undone.", "Remove plan",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                controller.delete(selectedPlanId);
            }
        }
    }
}
