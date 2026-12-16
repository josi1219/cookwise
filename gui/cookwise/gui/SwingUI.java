package cookwise.gui;

import cookwise.model.MatchResult;
import cookwise.model.Recipe;
import cookwise.service.RecipeManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class SwingUI {
    private final RecipeManager manager;
    private final JFrame frame;
    private final JTextField ingredientField;
    private final DefaultTableModel recipeModel;
    private final JTable recipeTable;
    private final JTextArea detailsArea;
    private final DefaultTableModel resultModel;
    private final JTable resultTable;
    private final JLabel statusLabel;

    private ArrayList<Recipe> recipes;
    private ArrayList<MatchResult> lastResults;

    public SwingUI(RecipeManager manager) {
        this.manager = manager;
        this.recipes = new ArrayList<>();
        this.lastResults = new ArrayList<>();

        frame = new JFrame("CookWise");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ingredientField = new JTextField(28);
        JButton matchButton = new JButton("Match");
        JButton refreshButton = new JButton("Refresh");

        JPanel fieldPanel = new JPanel(new BorderLayout(6, 0));
        fieldPanel.add(new JLabel("Available ingredients (comma separated):"), BorderLayout.WEST);
        fieldPanel.add(ingredientField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(matchButton);
        buttonPanel.add(refreshButton);

        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        inputPanel.add(fieldPanel, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);

        recipeModel = readOnlyModel(new String[] {"ID", "Title", "Prep (mins)", "Servings", "Ingredients"});
        recipeTable = new JTable(recipeModel);
        recipeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recipeTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        recipeTable.getColumnModel().getColumn(1).setPreferredWidth(170);

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        detailsArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JSplitPane browsePane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(recipeTable), new JScrollPane(detailsArea));
        browsePane.setResizeWeight(0.45);

        resultModel = readOnlyModel(new String[] {"Recipe", "Coverage %", "Prep (mins)", "Servings", "Missing ingredients"});
        resultTable = new JTable(resultModel);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane resultScroll = new JScrollPane(resultTable);
        resultScroll.setPreferredSize(new Dimension(800, 180));

        statusLabel = new JLabel(" ");
        JPanel resultsPanel = new JPanel(new BorderLayout(0, 4));
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        resultsPanel.add(statusLabel, BorderLayout.NORTH);
        resultsPanel.add(resultScroll, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 6));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        centerPanel.add(browsePane, BorderLayout.CENTER);
        centerPanel.add(resultsPanel, BorderLayout.SOUTH);

        frame.setLayout(new BorderLayout());
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);

        matchButton.addActionListener(e -> runMatch());
        refreshButton.addActionListener(e -> reload());
        ingredientField.addActionListener(e -> runMatch());

        recipeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedRecipe();
            }
        });
        resultTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    focusSelectedResult();
                }
            }
        });

        frame.setSize(980, 700);
        frame.setMinimumSize(new Dimension(760, 520));
        frame.setLocationRelativeTo(null);
    }

    public void show() {
        reload();
        frame.setVisible(true);
    }

    private void reload() {
        try {
            manager.refresh();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(frame, "Storage error: " + e.getMessage(), "CookWise", JOptionPane.ERROR_MESSAGE);
            return;
        }
        recipes = manager.getAllRecipes();
        recipeModel.setRowCount(0);
        for (Recipe recipe : recipes) {
            recipeModel.addRow(new Object[] {
                recipe.getId(), recipe.getTitle(), recipe.getPreparationTime(), recipe.getServings(), recipe.getIngredients().size()
            });
        }
        detailsArea.setText("");
        resultModel.setRowCount(0);
        lastResults = new ArrayList<>();
        statusLabel.setText("Loaded " + recipes.size() + " recipe(s) from " + manager.getStorageName() + ".");
        if (recipeModel.getRowCount() > 0) {
            recipeTable.setRowSelectionInterval(0, 0);
        }
    }

    private void showSelectedRecipe() {
        int row = recipeTable.getSelectedRow();
        if (row < 0 || row >= recipes.size()) {
            detailsArea.setText("");
            return;
        }
        detailsArea.setText(recipes.get(row).getDetails());
        detailsArea.setCaretPosition(0);
    }

    private void runMatch() {
        String input = ingredientField.getText().trim();
        if (input.length() == 0) {
            JOptionPane.showMessageDialog(frame, "Enter at least one ingredient, separated by commas.", "CookWise", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        lastResults = manager.searchByIngredients(input);
        resultModel.setRowCount(0);
        for (MatchResult result : lastResults) {
            String missing = result.isComplete() ? "none" : joinList(result.getMissingIngredients());
            resultModel.addRow(new Object[] {
                result.getRecipe().getTitle(),
                result.getCoverage() + "%",
                result.getRecipe().getPreparationTime(),
                result.getRecipe().getServings(),
                missing
            });
        }
        if (lastResults.size() == 0) {
            statusLabel.setText("No stored recipe contains any of the entered ingredients. Check the spelling or add recipes to your collection.");
        } else {
            statusLabel.setText(lastResults.size() + " matching recipe(s). Double-click a row to show the recipe.");
            resultTable.setRowSelectionInterval(0, 0);
        }
    }

    private void focusSelectedResult() {
        int row = resultTable.getSelectedRow();
        if (row < 0 || row >= lastResults.size()) {
            return;
        }
        String id = lastResults.get(row).getRecipe().getId();
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId().equals(id)) {
                recipeTable.setRowSelectionInterval(i, i);
                recipeTable.scrollRectToVisible(recipeTable.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private String joinList(ArrayList<String> items) {
        String text = "";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text += ", ";
            }
            text += items.get(i);
        }
        return text;
    }
}
