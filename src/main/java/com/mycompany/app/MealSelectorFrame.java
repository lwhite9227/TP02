package com.mycompany.app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Swing-based GUI for the Smart Meal Selector.
 */
public class MealSelectorFrame extends JFrame {
    private static final Color BACKGROUND = new Color(245, 240, 232);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color ACCENT = new Color(42, 57, 79);
    private static final Color ACCENT_LIGHT = new Color(231, 239, 248);
    private static final Color HIGHLIGHT = new Color(216, 166, 74);
    private static final Color TEXT = new Color(38, 38, 38);
    private static final Color MUTED = new Color(102, 102, 102);

    private final RecipeManager recipeManager;
    private Recipe currentRecipe;

    private final JLabel lastCuisineValueLabel = new JLabel();
    private final JLabel cuisineValueLabel = new JLabel("Waiting for a dinner suggestion");
    private final JLabel dishValueLabel = new JLabel("Press Randomize Dinner to begin");
    private final JLabel cookTimeValueLabel = new JLabel("—");
    private final JTextArea descriptionArea = createReadOnlyArea();
    private final JTextArea ingredientsArea = createReadOnlyArea();
    private final JTextArea instructionsArea = createReadOnlyArea();
    private final JTextArea cuisinesArea = createReadOnlyArea();
    private final JLabel statusLabel = new JLabel("Choose a meal, then accept it to save the cuisine for next time.");
    private final JCheckBox ignoreRulesCheck = new JCheckBox("Ignore repeat rules");
    private final JButton randomizeButton = new JButton("Randomize Dinner");
    private final JButton rerollButton = new JButton("Reroll");
    private final JButton acceptButton = new JButton("Accept Recipe");

    public MealSelectorFrame(RecipeManager recipeManager) {
        super("Smart Meal Selector");
        this.recipeManager = recipeManager;

        configureLookAndFeel();
        configureFrame();
        setContentPane(buildContent());
        refreshCuisineOverview();
        randomizeDinner();
    }

    private void configureLookAndFeel() {
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("TextArea.font", new Font("SansSerif", Font.PLAIN, 14));
        UIManager.put("Label.font", new Font("SansSerif", Font.PLAIN, 14));
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 780);
        setMinimumSize(new Dimension(980, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        root.setBackground(BACKGROUND);

        root.add(buildHeaderPanel(), BorderLayout.NORTH);
        root.add(buildCenterPanel(), BorderLayout.CENTER);
        root.add(buildFooterPanel(), BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("Smart Meal Selector");
        title.setFont(new Font("Serif", Font.BOLD, 34));
        title.setForeground(ACCENT);

        JLabel subtitle = new JLabel("A polished dinner randomizer for families and teams");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);

        JPanel titleBlock = new JPanel(new GridBagLayout());
        titleBlock.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        titleBlock.add(title, constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(4, 0, 0, 0);
        titleBlock.add(subtitle, constraints);

        JLabel cuisineTag = new JLabel("Previous cuisine: ");
        cuisineTag.setForeground(MUTED);
        cuisineTag.setFont(new Font("SansSerif", Font.BOLD, 14));
        lastCuisineValueLabel.setForeground(ACCENT);
        lastCuisineValueLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel cuisinePanel = new JPanel(new BorderLayout(6, 6));
        cuisinePanel.setOpaque(false);
        cuisinePanel.add(cuisineTag, BorderLayout.WEST);
        cuisinePanel.add(lastCuisineValueLabel, BorderLayout.CENTER);

        JPanel stackedContent = new JPanel(new BorderLayout(8, 8));
        stackedContent.setOpaque(false);
        stackedContent.add(titleBlock, BorderLayout.NORTH);
        stackedContent.add(new JSeparator(SwingConstants.HORIZONTAL), BorderLayout.CENTER);
        stackedContent.add(cuisinePanel, BorderLayout.SOUTH);

        header.add(stackedContent, BorderLayout.CENTER);

        return header;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);

        center.add(buildRecipePanel(), BorderLayout.CENTER);
        center.add(buildSidePanel(), BorderLayout.EAST);

        return center;
    }

    private JPanel buildRecipePanel() {
        JPanel card = createCardPanel("Recipe Details");
        card.setLayout(new BorderLayout(14, 14));

        JPanel summaryPanel = new JPanel(new GridBagLayout());
        summaryPanel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 12);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 0.0;

        addSummaryRow(summaryPanel, constraints, 0, "Cuisine", cuisineValueLabel);
        addSummaryRow(summaryPanel, constraints, 1, "Dish", dishValueLabel);
        addSummaryRow(summaryPanel, constraints, 2, "Cook Time", cookTimeValueLabel);

        JPanel textBlocks = new JPanel(new GridBagLayout());
        textBlocks.setOpaque(false);
        GridBagConstraints textConstraints = new GridBagConstraints();
        textConstraints.gridx = 0;
        textConstraints.weightx = 1.0;
        textConstraints.fill = GridBagConstraints.BOTH;
        textConstraints.insets = new Insets(0, 0, 12, 0);

        textConstraints.gridy = 0;
        textConstraints.weighty = 0.2;
        textBlocks.add(createTextSection("Description", descriptionArea, 110), textConstraints);

        textConstraints.gridy = 1;
        textConstraints.weighty = 0.35;
        textBlocks.add(createTextSection("Ingredients", ingredientsArea, 160), textConstraints);

        textConstraints.gridy = 2;
        textConstraints.weighty = 0.45;
        textBlocks.add(createTextSection("Instructions", instructionsArea, 200), textConstraints);

        card.add(summaryPanel, BorderLayout.NORTH);
        card.add(textBlocks, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildSidePanel() {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(320, 0));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(0, 0, 16, 0);

        constraints.gridy = 0;
        constraints.weighty = 0.12;
        column.add(buildRulesCard(), constraints);

        constraints.gridy = 1;
        constraints.weighty = 0.88;
        column.add(buildCuisineCard(), constraints);

        return column;
    }

    private JPanel buildRulesCard() {
        JPanel card = createCardPanel("Controls");
        card.setLayout(new GridBagLayout());

        ignoreRulesCheck.setOpaque(false);
        ignoreRulesCheck.setFont(new Font("SansSerif", Font.BOLD, 14));
        ignoreRulesCheck.setForeground(TEXT);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(6, 4, 10, 4);
        constraints.anchor = GridBagConstraints.WEST;
        card.add(ignoreRulesCheck, constraints);

        JPanel buttonRow = new JPanel(new GridBagLayout());
        buttonRow.setOpaque(false);
        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.insets = new Insets(0, 4, 0, 4);
        buttonConstraints.fill = GridBagConstraints.HORIZONTAL;
        buttonConstraints.weightx = 1.0;

        stylePrimaryButton(randomizeButton);
        styleSecondaryButton(rerollButton);
        styleAccentButton(acceptButton);

        randomizeButton.addActionListener(event -> randomizeDinner());
        rerollButton.addActionListener(event -> rerollDinner());
        acceptButton.addActionListener(event -> acceptCurrentRecipe());

        buttonConstraints.gridy = 0;
        buttonConstraints.gridx = 0;
        buttonRow.add(randomizeButton, buttonConstraints);
        buttonConstraints.gridx = 1;
        buttonRow.add(rerollButton, buttonConstraints);
        buttonConstraints.gridx = 2;
        buttonRow.add(acceptButton, buttonConstraints);

        constraints.gridy = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        card.add(buttonRow, constraints);

        return card;
    }

    private JPanel buildCuisineCard() {
        JPanel card = createCardPanel("Available Cuisines");
        card.setLayout(new BorderLayout(8, 8));

        cuisinesArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        cuisinesArea.setBackground(CARD_BACKGROUND);
        cuisinesArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scrollPane = new JScrollPane(cuisinesArea);
        scrollPane.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);

        JLabel note = new JLabel("Accepting a meal saves that cuisine for the next round.");
        note.setForeground(MUTED);
        note.setFont(new Font("SansSerif", Font.ITALIC, 12));

        card.add(scrollPane, BorderLayout.CENTER);
        card.add(note, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout(12, 12));
        footer.setOpaque(false);

        statusLabel.setForeground(ACCENT);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setBorder(new EmptyBorder(4, 2, 0, 2));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(HIGHLIGHT);
        accentBar.setPreferredSize(new Dimension(0, 4));
        accentBar.setBorder(new RoundedBorder());

        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(accentBar, BorderLayout.SOUTH);

        return footer;
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new ShadowBorder(),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(225, 225, 225), 1, true),
                        new EmptyBorder(14, 14, 14, 14))));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setForeground(ACCENT);
        panel.add(heading, BorderLayout.NORTH);

        return panel;
    }

    private void addSummaryRow(JPanel panel, GridBagConstraints constraints, int row, String label, JLabel value) {
        constraints.gridy = row;

        JLabel rowLabel = new JLabel(label + ":");
        rowLabel.setForeground(MUTED);
        rowLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        constraints.gridx = 0;
        constraints.weightx = 0.0;
        panel.add(rowLabel, constraints);

        value.setForeground(TEXT);
        value.setFont(new Font("SansSerif", Font.PLAIN, 15));
        constraints.gridx = 1;
        constraints.weightx = 1.0;
        panel.add(value, constraints);
    }

    private JPanel createTextSection(String title, JTextArea area, int preferredHeight) {
        JPanel section = new JPanel(new BorderLayout(6, 6));
        section.setOpaque(false);

        JLabel heading = new JLabel(title);
        heading.setForeground(ACCENT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 14));

        area.setBackground(CARD_BACKGROUND);
        area.setBorder(new EmptyBorder(10, 10, 10, 10));
        area.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        scrollPane.setPreferredSize(new Dimension(0, preferredHeight));
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);

        section.add(heading, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        return section;
    }

    private JTextArea createReadOnlyArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(TEXT);
        area.setBackground(CARD_BACKGROUND);
        return area;
    }

    private void stylePrimaryButton(JButton button) {
        styleButton(button, ACCENT, Color.WHITE);
    }

    private void styleSecondaryButton(JButton button) {
        styleButton(button, new Color(236, 231, 222), TEXT);
    }

    private void styleAccentButton(JButton button) {
        styleButton(button, HIGHLIGHT, Color.WHITE);
    }

    private void styleButton(JButton button, Color backgroundColor, Color foregroundColor) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBackground(backgroundColor);
        button.setForeground(foregroundColor);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBorder(new EmptyBorder(10, 12, 10, 12));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    private void randomizeDinner() {
        currentRecipe = recipeManager.getRandomRecipe(ignoreRulesCheck.isSelected());
        updateRecipeCard(currentRecipe);
        acceptButton.setEnabled(true);
        rerollButton.setEnabled(true);
        statusLabel.setText("A new recipe is ready. Accept it to save the cuisine, or reroll for another option.");
    }

    private void rerollDinner() {
        randomizeDinner();
        statusLabel.setText("Rerolled the meal suggestion.");
    }

    private void acceptCurrentRecipe() {
        if (currentRecipe == null) {
            statusLabel.setText("No recipe is selected yet.");
            return;
        }

        recipeManager.saveLastCuisine(currentRecipe.getCuisine());
        refreshCuisineOverview();
        updateLastCuisineLabel();
        statusLabel.setText("Saved " + currentRecipe.getCuisine() + " as the last accepted cuisine.");
    }

    private void updateRecipeCard(Recipe recipe) {
        if (recipe == null) {
            cuisineValueLabel.setText("—");
            dishValueLabel.setText("—");
            cookTimeValueLabel.setText("—");
            descriptionArea.setText("");
            ingredientsArea.setText("");
            instructionsArea.setText("");
            return;
        }

        cuisineValueLabel.setText(recipe.getCuisine());
        dishValueLabel.setText(recipe.getName());
        cookTimeValueLabel.setText(recipe.getCookTime() + " minutes");
        descriptionArea.setText(recipe.getDescription());
        ingredientsArea.setText(formatIngredients(recipe.getIngredients()));
        instructionsArea.setText(recipe.getInstructions());

        descriptionArea.setCaretPosition(0);
        ingredientsArea.setCaretPosition(0);
        instructionsArea.setCaretPosition(0);
        updateLastCuisineLabel();
    }

    private void updateLastCuisineLabel() {
        String lastCuisine = recipeManager.getLastCuisine();
        lastCuisineValueLabel.setText(lastCuisine == null || lastCuisine.isBlank() ? "No cuisine saved yet" : lastCuisine);
    }

    private void refreshCuisineOverview() {
        List<String> cuisines = recipeManager.getAvailableCuisines().stream()
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());

        StringBuilder builder = new StringBuilder();
        for (String cuisine : cuisines) {
            int recipeCount = recipeManager.getRecipesByCuisine(cuisine).size();
            builder.append(String.format("%-14s %2d recipes%n", cuisine, recipeCount));
        }

        cuisinesArea.setText(builder.toString().trim());
        cuisinesArea.setCaretPosition(0);
    }

    private String formatIngredients(List<String> ingredients) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < ingredients.size(); i++) {
            builder.append(i + 1).append(". ").append(ingredients.get(i));
            if (i < ingredients.size() - 1) {
                builder.append(System.lineSeparator());
            }
        }
        return builder.toString();
    }

    private static class ShadowBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D graphics2D = (Graphics2D) graphics.create();
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.setColor(new Color(0, 0, 0, 18));
            graphics2D.drawRoundRect(x, y, width - 1, height - 1, 18, 18);
            graphics2D.dispose();
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(4, 4, 4, 4);
        }

        @Override
        public Insets getBorderInsets(Component component, Insets insets) {
            insets.set(4, 4, 4, 4);
            return insets;
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
            Graphics2D graphics2D = (Graphics2D) graphics.create();
            graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics2D.setColor(HIGHLIGHT.darker());
            graphics2D.fillRoundRect(x, y, width, height, 12, 12);
            graphics2D.dispose();
        }
    }
}
