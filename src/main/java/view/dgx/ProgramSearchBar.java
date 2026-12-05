package view.dgx;

import interface_adapter.dgx.PlanController;
import interface_adapter.search_programs.ProgramResultRow;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsState;
import interface_adapter.search_programs.SearchProgramsViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Set;
import java.util.UUID;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import view.ScrollSettings;

/** Inline program search with matching programs shown in a dropdown popup. */
final class ProgramSearchBar extends JPanel implements PropertyChangeListener {
    private static final int DEBOUNCE_MS = 200;
    private static final int POPUP_WIDTH = 390;
    private static final int POPUP_HEIGHT = 280;

    private final UUID planId;
    private final SearchProgramsController searchController;
    private final PlanController planController;
    private final JTextField query = new JTextField();
    private final JButton addSelected = new JButton("Add");
    private final JPopupMenu resultsPopup = new JPopupMenu();
    private final JPanel results = new JPanel();
    private final Timer debounce = new Timer(DEBOUNCE_MS, e -> search());
    private ProgramResultRow selectedProgram;
    private boolean settingSelection;

    ProgramSearchBar(UUID planId, SearchProgramsViewModel viewModel, SearchProgramsController searchController,
            PlanController planController) {
        super(new BorderLayout());
        this.planId = planId;
        this.searchController = searchController;
        this.planController = planController;

        query.putClientProperty("JTextField.placeholderText", "Search programs");
        query.putClientProperty("JTextField.showClearButton", true);
        query.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                queryChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                queryChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                queryChanged();
            }
        });
        query.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "search-programs");
        query.getActionMap().put("search-programs", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                debounce.stop();
                search();
            }
        });
        debounce.setRepeats(false);
        addSelected.setEnabled(false);
        addSelected.setFocusable(false);
        addSelected.addActionListener(e -> addSelectedProgram());

        results.setLayout(new BoxLayout(results, BoxLayout.Y_AXIS));
        results.setBorder(new EmptyBorder(2, 4, 2, 4));
        resultsPopup.setLayout(new BorderLayout());
        JScrollPane resultScrollPane = new JScrollPane(results);
        resultScrollPane.getVerticalScrollBar().setUnitIncrement(ScrollSettings.UNIT_INCREMENT);
        resultsPopup.add(resultScrollPane, BorderLayout.CENTER);
        resultsPopup.setFocusable(false);

        JPanel input = new JPanel(new BorderLayout(6, 0));
        input.add(query, BorderLayout.CENTER);
        input.add(addSelected, BorderLayout.EAST);
        add(input, BorderLayout.CENTER);
        viewModel.addPropertyChangeListener(this);
    }

    private void queryChanged() {
        resultsPopup.setVisible(false);
        if (!settingSelection) {
            selectedProgram = null;
            addSelected.setEnabled(false);
        }
        if (query.getText().isBlank()) {
            debounce.stop();
        } else {
            debounce.restart();
        }
    }

    private void search() {
        String text = query.getText().trim();
        if (!text.isEmpty()) {
            searchController.execute(text, Set.of());
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(event));
            return;
        }
        if (query.getText().isBlank()) {
            return;
        }
        SearchProgramsState state = (SearchProgramsState) event.getNewValue();
        results.removeAll();
        if (!state.getMessage().isEmpty()) {
            JLabel message = new JLabel(state.getMessage());
            message.setBorder(new EmptyBorder(8, 8, 8, 8));
            results.add(message);
        } else {
            for (ProgramResultRow row : state.getResults()) {
                results.add(resultRow(row));
            }
        }
        results.revalidate();
        results.repaint();
        showResultsPopup();
    }

    private JPanel resultRow(ProgramResultRow result) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE5E5E5)), new EmptyBorder(6, 6, 6, 6)));
        JPanel details = new JPanel(new BorderLayout(0, 2));
        details.setOpaque(false);
        JLabel name = new JLabel(result.getTitle());
        name.setFont(name.getFont().deriveFont(Font.PLAIN, 13f));
        JLabel meta = new JLabel(result.getCode() + " · " + result.getType());
        meta.setForeground(UIManager.getColor("Label.disabledForeground"));
        meta.setFont(meta.getFont().deriveFont(11f));
        details.add(name, BorderLayout.NORTH);
        details.add(meta, BorderLayout.CENTER);
        MouseAdapter selectResult = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                selectProgram(result);
            }
        };
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(selectResult);
        details.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        details.addMouseListener(selectResult);
        name.addMouseListener(selectResult);
        meta.addMouseListener(selectResult);
        row.add(details, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private void selectProgram(ProgramResultRow program) {
        debounce.stop();
        selectedProgram = program;
        addSelected.setEnabled(true);
        settingSelection = true;
        query.setText(program.getTitle());
        settingSelection = false;
        resultsPopup.setVisible(false);
    }

    private void addSelectedProgram() {
        if (selectedProgram == null) {
            return;
        }
        planController.addProgram(planId, selectedProgram.getCode());
        selectedProgram = null;
        addSelected.setEnabled(false);
        debounce.stop();
        query.setText("");
        resultsPopup.setVisible(false);
    }

    private void showResultsPopup() {
        if (!query.isShowing()) {
            return;
        }
        int contentHeight = Math.min(POPUP_HEIGHT, Math.max(42, results.getPreferredSize().height + 8));
        resultsPopup.setPopupSize(Math.max(POPUP_WIDTH, query.getWidth()), contentHeight);
        resultsPopup.show(query, 0, query.getHeight());
    }
}
