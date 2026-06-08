/*
 * GameWindow.java — Swing GUI for the Java Bingo Game.
 * Features a modern dark theme, custom card creation screen with validation,
 * interactive card marking, a visual timer for the 5-second auto-call mode,
 * and a mini-card tracking CPU opponent progress.
 */
package bingogame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Main GUI frame for the Bingo game.
 * Manages the screen transition (Welcome -> Custom Setup -> Gameplay)
 * and holds all interactive GUI logic.
 *
 * @author hp
 */
public class GameWindow {

    // ── Welcoming Light Theme Palette ──
    private static final Color BG_DARK = new Color(243, 244, 246);      // Light warm gray container background
    private static final Color BG_PANEL = new Color(255, 255, 255);     // Clean pure white panel card
    private static final Color BG_CELL = new Color(229, 231, 235);      // Soft gray for unmarked numbers
    private static final Color ACCENT_CYAN = new Color(13, 148, 136);    // Warm teal for header accent
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);     // Friendly Royal Blue for actions
    private static final Color COLOR_GREEN = new Color(16, 185, 129);    // Bright emerald green for correct marks
    private static final Color COLOR_RED = new Color(239, 68, 68);       // Crisp coral red for wrong marks/errors
    private static final Color COLOR_MAGENTA = new Color(217, 70, 239);   // Bright magenta for FREE cells
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);     // High contrast dark charcoal for primary text
    private static final Color TEXT_MUTED = new Color(75, 85, 99);       // Balanced slate grey for subtext

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 48);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 18);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BALL = new Font("Segoe UI", Font.BOLD, 42);

    private JFrame frame;
    private JPanel mainContainer;
    private CardLayout cardLayout;

    // Players & Game State
    private Player humanPlayer;
    private Player cpuPlayer;
    private BingoCaller caller;
    private int roundNumber = 1;
    private boolean isCustomMode = false;

    // Timer Variables
    private Timer autoCallTimer;
    private final int TIMER_DURATION_MS = 5000;
    private int timerRemainingMs = TIMER_DURATION_MS;
    private boolean isAutoCallActive = false;

    // GUI Components — Welcome Panel
    private JTextField nameInputField;
    private JRadioButton autoCardRadio;
    private JRadioButton customCardRadio;

    // GUI Components — Custom Setup Panel
    private JTextField[][] setupFields;
    private JLabel setupErrorLabel;

    // GUI Components — Gameplay Panel
    private JButton[][] humanCardButtons;
    private JPanel[][] cpuCardMiniCells;
    private JLabel callBallLabel;
    private JLabel roundLabel;
    private JLabel scoreLabel;
    private JLabel statusLogLabel;
    private JProgressBar timerProgressBar;
    private JButton autoPlayToggleButton;
    private JButton callNextButton;
    private DefaultListModel<String> historyListModel;

    public GameWindow() {
        initializeFrame();
    }

    private void initializeFrame() {
        frame = new JFrame("Classic Bingo CLI-GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 680);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(BG_DARK);

        // Add Screens
        mainContainer.add(createWelcomePanel(), "WELCOME");
        mainContainer.add(createCustomSetupPanel(), "SETUP");
        mainContainer.add(createGameplayPanel(), "GAMEPLAY");

        frame.add(mainContainer);
        cardLayout.show(mainContainer, "WELCOME");

        // Timer to handle auto-calling (updates progress bar every 100ms)
        autoCallTimer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isAutoCallActive) {
                    timerRemainingMs -= 100;
                    if (timerRemainingMs <= 0) {
                        timerRemainingMs = TIMER_DURATION_MS;
                        drawNextNumber();
                    }
                    timerProgressBar.setValue(timerRemainingMs);
                }
            }
        });
    }

    public void show() {
        frame.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════
    //  Screen 1: Welcome Screen
    // ═══════════════════════════════════════════════════════════
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("B I N G O", JLabel.CENTER);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(ACCENT_CYAN);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Play against the machine. Classic 75-Ball.", JLabel.CENTER);
        subtitleLabel.setFont(FONT_SUBTITLE);
        subtitleLabel.setForeground(TEXT_MUTED);
        gbc.gridy = 1;
        panel.add(subtitleLabel, gbc);

        // Spacer
        gbc.gridy = 2;
        panel.add(Box.createVerticalStrut(20), gbc);

        // Name input label
        JLabel nameLabel = new JLabel("Enter Your Name:");
        nameLabel.setFont(FONT_HEADER);
        nameLabel.setForeground(TEXT_PRIMARY);
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(nameLabel, gbc);

        // Name textfield
        nameInputField = new JTextField("Player");
        nameInputField.setFont(FONT_SUBTITLE);
        nameInputField.setBackground(BG_PANEL);
        nameInputField.setForeground(TEXT_PRIMARY);
        nameInputField.setCaretColor(TEXT_PRIMARY);
        nameInputField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        gbc.gridx = 1;
        panel.add(nameInputField, gbc);

        // Card mode selection
        JLabel modeLabel = new JLabel("Bingo Card Generation:");
        modeLabel.setFont(FONT_BODY);
        modeLabel.setForeground(TEXT_MUTED);
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(modeLabel, gbc);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        radioPanel.setBackground(BG_DARK);

        autoCardRadio = new JRadioButton("Auto-Generate Card", true);
        autoCardRadio.setFont(FONT_BODY);
        autoCardRadio.setForeground(TEXT_PRIMARY);
        autoCardRadio.setBackground(BG_DARK);
        autoCardRadio.setFocusPainted(false);

        customCardRadio = new JRadioButton("Manually Input Numbers", false);
        customCardRadio.setFont(FONT_BODY);
        customCardRadio.setForeground(TEXT_PRIMARY);
        customCardRadio.setBackground(BG_DARK);
        customCardRadio.setFocusPainted(false);

        ButtonGroup cardGroup = new ButtonGroup();
        cardGroup.add(autoCardRadio);
        cardGroup.add(customCardRadio);

        radioPanel.add(autoCardRadio);
        radioPanel.add(customCardRadio);

        gbc.gridx = 1;
        panel.add(radioPanel, gbc);

        // Start Game Button
        JButton startBtn = new JButton("CONTINUE");
        startBtn.setFont(FONT_HEADER);
        startBtn.setBackground(ACCENT_BLUE);
        startBtn.setForeground(Color.BLACK);
        startBtn.setFocusPainted(false);
        startBtn.setBorder(new EmptyBorder(12, 30, 12, 30));
        startBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        startBtn.addActionListener(e -> {
            String name = nameInputField.getText().trim();
            if (name.isEmpty()) name = "Player";
            humanPlayer = new Player(name, true);
            cpuPlayer = new Player("RoboCPU", false);

            isCustomMode = customCardRadio.isSelected();
            if (isCustomMode) {
                clearCustomSetupFields();
                cardLayout.show(mainContainer, "SETUP");
            } else {
                startNewRound();
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(startBtn, gbc);

        return panel;
    }

    // ═══════════════════════════════════════════════════════════
    //  Screen 2: Custom Card Setup Screen
    // ═══════════════════════════════════════════════════════════
    private JPanel createCustomSetupPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Instructions
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setBackground(BG_DARK);
        JLabel title = new JLabel("Design Your Bingo Card", JLabel.CENTER);
        title.setFont(FONT_HEADER);
        title.setForeground(ACCENT_CYAN);
        headerPanel.add(title, BorderLayout.NORTH);

        JLabel rulesText = new JLabel("<html><center>Input numbers inside valid column ranges:<br>" +
                "<b>B</b>: 1–15 | <b>I</b>: 16–30 | <b>N</b>: 31–45 | <b>G</b>: 46–60 | <b>O</b>: 61–75<br>" +
                "Center cell is pre-set to <b>FREE</b>. No duplicate numbers allowed.</center></html>", JLabel.CENTER);
        rulesText.setFont(FONT_BODY);
        rulesText.setForeground(TEXT_MUTED);
        headerPanel.add(rulesText, BorderLayout.CENTER);

        panel.add(headerPanel, BorderLayout.NORTH);

        // 5x5 Grid Panel
        JPanel gridPanel = new JPanel(new GridLayout(6, 5, 8, 8)); // 6 rows to include headers B I N G O
        gridPanel.setBackground(BG_DARK);
        gridPanel.setBorder(new EmptyBorder(20, 100, 20, 100));

        // Column Headers (B-I-N-G-O)
        String[] bHeaders = {"B", "I", "N", "G", "O"};
        for (String colHeader : bHeaders) {
            JLabel lbl = new JLabel(colHeader, JLabel.CENTER);
            lbl.setFont(FONT_HEADER);
            lbl.setForeground(ACCENT_CYAN);
            gridPanel.add(lbl);
        }

        setupFields = new JTextField[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (r == 2 && c == 2) {
                    JTextField freeField = new JTextField("FREE");
                    freeField.setHorizontalAlignment(JTextField.CENTER);
                    freeField.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    freeField.setBackground(COLOR_MAGENTA);
                    freeField.setForeground(Color.WHITE);
                    freeField.setEnabled(false);
                    freeField.setEditable(false);
                    gridPanel.add(freeField);
                    setupFields[r][c] = freeField;
                } else {
                    JTextField cellField = new JTextField();
                    cellField.setHorizontalAlignment(JTextField.CENTER);
                    cellField.setFont(FONT_HEADER);
                    cellField.setBackground(BG_PANEL);
                    cellField.setForeground(TEXT_PRIMARY);
                    cellField.setCaretColor(TEXT_PRIMARY);
                    cellField.setBorder(new LineBorder(new Color(209, 213, 219), 1, true));
                    gridPanel.add(cellField);
                    setupFields[r][c] = cellField;
                }
            }
        }
        panel.add(gridPanel, BorderLayout.CENTER);

        // Error display & action buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(BG_DARK);

        setupErrorLabel = new JLabel("", JLabel.CENTER);
        setupErrorLabel.setFont(FONT_BODY);
        setupErrorLabel.setForeground(COLOR_RED);
        bottomPanel.add(setupErrorLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(BG_DARK);

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(FONT_BODY);
        backBtn.setBackground(BG_PANEL);
        backBtn.setForeground(Color.BLACK);
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                new EmptyBorder(8, 20, 8, 20)
        ));
        backBtn.addActionListener(e -> cardLayout.show(mainContainer, "WELCOME"));
        buttonPanel.add(backBtn);

        JButton autoFillBtn = new JButton("AUTOFILL");
        autoFillBtn.setFont(FONT_BODY);
        autoFillBtn.setBackground(BG_PANEL);
        autoFillBtn.setForeground(Color.BLACK);
        autoFillBtn.setFocusPainted(false);
        autoFillBtn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                new EmptyBorder(8, 20, 8, 20)
        ));
        autoFillBtn.addActionListener(e -> autoFillCustomCard());
        buttonPanel.add(autoFillBtn);

        JButton confirmBtn = new JButton("START GAME");
        confirmBtn.setFont(FONT_BODY);
        confirmBtn.setBackground(COLOR_GREEN);
        confirmBtn.setForeground(Color.BLACK);
        confirmBtn.setFocusPainted(false);
        confirmBtn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_GREEN.darker(), 1, true),
                new EmptyBorder(8, 24, 8, 24)
        ));
        confirmBtn.addActionListener(e -> validateAndStartGame());
        buttonPanel.add(confirmBtn);

        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void clearCustomSetupFields() {
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (!(r == 2 && c == 2)) {
                    setupFields[r][c].setText("");
                    setupFields[r][c].setBackground(BG_PANEL);
                    setupFields[r][c].setBorder(new LineBorder(BG_CELL, 1, true));
                }
            }
        }
        setupErrorLabel.setText("");
    }

    private void autoFillCustomCard() {
        // Generate a random temporary card values
        BingoCard tempCard = new BingoCard();
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (!(r == 2 && c == 2)) {
                    setupFields[r][c].setText(String.valueOf(tempCard.getNumber(r, c)));
                    setupFields[r][c].setBackground(BG_PANEL);
                    setupFields[r][c].setBorder(new LineBorder(new Color(209, 213, 219), 1, true));
                }
            }
        }
        setupErrorLabel.setText("");
    }

    private void validateAndStartGame() {
        int[][] cardVals = new int[5][5];
        Set<Integer> duplicatesCheck = new HashSet<>();
        boolean hasError = false;

        // Reset display colors
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                if (!(r == 2 && c == 2)) {
                    setupFields[r][c].setBackground(BG_PANEL);
                    setupFields[r][c].setForeground(TEXT_PRIMARY);
                    setupFields[r][c].setBorder(new LineBorder(new Color(209, 213, 219), 1, true));
                }
            }
        }

        for (int c = 0; c < 5; c++) {
            int minVal = BingoCard.COLUMN_RANGES[c][0];
            int maxVal = BingoCard.COLUMN_RANGES[c][1];
            String colName = BingoCard.LETTERS[c];

            for (int r = 0; r < 5; r++) {
                if (r == 2 && c == 2) {
                    cardVals[r][c] = 0;
                    continue;
                }

                String text = setupFields[r][c].getText().trim();
                if (text.isEmpty()) {
                    setupFields[r][c].setBackground(new Color(254, 226, 226));
                    setupFields[r][c].setForeground(new Color(153, 27, 27));
                    setupFields[r][c].setBorder(new LineBorder(COLOR_RED, 1, true));
                    setupErrorLabel.setText("All cells must contain a number!");
                    hasError = true;
                    continue;
                }

                try {
                    int val = Integer.parseInt(text);
                    if (val < minVal || val > maxVal) {
                        setupFields[r][c].setBackground(new Color(254, 226, 226));
                        setupFields[r][c].setForeground(new Color(153, 27, 27));
                        setupFields[r][c].setBorder(new LineBorder(COLOR_RED, 1, true));
                        setupErrorLabel.setText(String.format("Column %s numbers must be between %d and %d!", colName, minVal, maxVal));
                        hasError = true;
                    } else if (duplicatesCheck.contains(val)) {
                        setupFields[r][c].setBackground(new Color(254, 226, 226));
                        setupFields[r][c].setForeground(new Color(153, 27, 27));
                        setupFields[r][c].setBorder(new LineBorder(COLOR_RED, 1, true));
                        setupErrorLabel.setText("Duplicate number found: " + val);
                        hasError = true;
                    } else {
                        cardVals[r][c] = val;
                        duplicatesCheck.add(val);
                    }
                } catch (NumberFormatException ex) {
                    setupFields[r][c].setBackground(new Color(254, 226, 226));
                    setupFields[r][c].setForeground(new Color(153, 27, 27));
                    setupFields[r][c].setBorder(new LineBorder(COLOR_RED, 1, true));
                    setupErrorLabel.setText("Numbers must be valid integers!");
                    hasError = true;
                }
            }
        }

        if (!hasError) {
            // Apply card to human player
            humanPlayer.setCard(new BingoCard(cardVals));
            startNewRound();
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  Screen 3: Gameplay Panel
    // ═══════════════════════════════════════════════════════════
    private JPanel createGameplayPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Info Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_PANEL);
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        roundLabel = new JLabel("ROUND 1", JLabel.LEFT);
        roundLabel.setFont(FONT_HEADER);
        roundLabel.setForeground(ACCENT_CYAN);
        topBar.add(roundLabel, BorderLayout.WEST);

        scoreLabel = new JLabel("Score: You 0 | CPU 0", JLabel.RIGHT);
        scoreLabel.setFont(FONT_HEADER);
        scoreLabel.setForeground(TEXT_PRIMARY);
        topBar.add(scoreLabel, BorderLayout.EAST);

        mainPanel.add(topBar, BorderLayout.NORTH);

        // Center split panel
        JPanel bodyPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        bodyPanel.setBackground(BG_DARK);

        // Left Side: Human Card Display
        JPanel humanCardPanel = new JPanel(new BorderLayout(5, 5));
        humanCardPanel.setBackground(BG_PANEL);
        humanCardPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel myCardTitle = new JLabel("Your Bingo Card (Click drawn numbers to mark)", JLabel.CENTER);
        myCardTitle.setFont(FONT_BODY);
        myCardTitle.setForeground(ACCENT_CYAN);
        humanCardPanel.add(myCardTitle, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(6, 5, 5, 5));
        gridPanel.setBackground(BG_PANEL);

        // Headers
        for (String letter : BingoCard.LETTERS) {
            JLabel lbl = new JLabel(letter, JLabel.CENTER);
            lbl.setFont(FONT_HEADER);
            lbl.setForeground(TEXT_PRIMARY);
            gridPanel.add(lbl);
        }

        humanCardButtons = new JButton[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                final int row = r;
                final int col = c;
                JButton btn = new JButton();
                btn.setFont(FONT_HEADER);
                btn.setBackground(BG_CELL);
                btn.setForeground(TEXT_PRIMARY);
                btn.setFocusPainted(false);
                btn.setBorder(new LineBorder(new Color(209, 213, 219), 1));
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                btn.addActionListener(e -> handleCardButtonClick(row, col));

                gridPanel.add(btn);
                humanCardButtons[row][col] = btn;
            }
        }
        humanCardPanel.add(gridPanel, BorderLayout.CENTER);
        bodyPanel.add(humanCardPanel);

        // Right Side: Game Controls & Status
        JPanel rightSidePanel = new JPanel(new GridBagLayout());
        rightSidePanel.setBackground(BG_DARK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // Current Ball Called
        JPanel ballPanel = new JPanel(new GridBagLayout());
        ballPanel.setBackground(BG_PANEL);
        ballPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel currentCallTitle = new JLabel("CURRENT CALL", JLabel.CENTER);
        currentCallTitle.setFont(FONT_BODY);
        currentCallTitle.setForeground(TEXT_MUTED);
        GridBagConstraints ballGbc = new GridBagConstraints();
        ballGbc.gridx = 0;
        ballGbc.gridy = 0;
        ballGbc.weightx = 1.0;
        ballPanel.add(currentCallTitle, ballGbc);

        callBallLabel = new JLabel("--", JLabel.CENTER);
        callBallLabel.setFont(FONT_BALL);
        callBallLabel.setForeground(ACCENT_CYAN);
        ballGbc.gridy = 1;
        ballPanel.add(callBallLabel, ballGbc);

        // 5-second countdown progress bar
        timerProgressBar = new JProgressBar(0, TIMER_DURATION_MS);
        timerProgressBar.setValue(TIMER_DURATION_MS);
        timerProgressBar.setForeground(ACCENT_BLUE);
        timerProgressBar.setBackground(BG_CELL);
        timerProgressBar.setBorderPainted(false);
        timerProgressBar.setPreferredSize(new Dimension(200, 8));
        ballGbc.gridy = 2;
        ballGbc.insets = new Insets(10, 20, 0, 20);
        ballPanel.add(timerProgressBar, ballGbc);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.3;
        rightSidePanel.add(ballPanel, gbc);

        // Mini Card / CPU status
        JPanel cpuMiniCardPanel = new JPanel(new BorderLayout(5, 5));
        cpuMiniCardPanel.setBackground(BG_PANEL);
        cpuMiniCardPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel cpuTitle = new JLabel("RoboCPU Opponent Progress", JLabel.CENTER);
        cpuTitle.setFont(FONT_BODY);
        cpuTitle.setForeground(TEXT_MUTED);
        cpuMiniCardPanel.add(cpuTitle, BorderLayout.NORTH);

        JPanel miniGrid = new JPanel(new GridLayout(5, 5, 2, 2));
        miniGrid.setBackground(BG_PANEL);
        cpuCardMiniCells = new JPanel[5][5];
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                JPanel miniCell = new JPanel();
                miniCell.setBackground(BG_CELL);
                miniCell.setBorder(new LineBorder(new Color(220, 224, 230), 1));
                miniCell.setPreferredSize(new Dimension(25, 25));
                miniGrid.add(miniCell);
                cpuCardMiniCells[r][c] = miniCell;
            }
        }
        cpuMiniCardPanel.add(miniGrid, BorderLayout.CENTER);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.6;
        gbc.weighty = 0.4;
        rightSidePanel.add(cpuMiniCardPanel, gbc);

        // History list panel
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBackground(BG_PANEL);
        historyPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel historyTitle = new JLabel("Drawn Numbers", JLabel.CENTER);
        historyTitle.setFont(FONT_BODY);
        historyTitle.setForeground(TEXT_MUTED);
        historyPanel.add(historyTitle, BorderLayout.NORTH);

        historyListModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyListModel);
        historyList.setFont(FONT_BODY);
        historyList.setBackground(BG_CELL);
        historyList.setForeground(TEXT_PRIMARY);
        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(null);
        historyPanel.add(scroll, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.4;
        rightSidePanel.add(historyPanel, gbc);

        // Lower Status and Buttons area
        statusLogLabel = new JLabel("Press Start Game to Begin Calling!", JLabel.CENTER);
        statusLogLabel.setFont(FONT_BODY);
        statusLogLabel.setForeground(TEXT_MUTED);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1;
        rightSidePanel.add(statusLogLabel, gbc);

        JPanel actionBtnGrid = new JPanel(new GridLayout(1, 3, 10, 0));
        actionBtnGrid.setBackground(BG_DARK);

        autoPlayToggleButton = new JButton("START AUTO-PLAY");
        autoPlayToggleButton.setBackground(ACCENT_BLUE);
        autoPlayToggleButton.setForeground(Color.BLACK);
        autoPlayToggleButton.setFocusPainted(false);
        autoPlayToggleButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        autoPlayToggleButton.addActionListener(e -> toggleAutoPlay());
        actionBtnGrid.add(autoPlayToggleButton);

        callNextButton = new JButton("CALL NEXT");
        callNextButton.setBackground(BG_PANEL);
        callNextButton.setForeground(Color.BLACK);
        callNextButton.setFocusPainted(false);
        callNextButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        callNextButton.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        callNextButton.addActionListener(e -> drawNextNumber());
        actionBtnGrid.add(callNextButton);

        JButton quitBtn = new JButton("QUIT GAME");
        quitBtn.setBackground(COLOR_RED);
        quitBtn.setForeground(Color.BLACK);
        quitBtn.setFocusPainted(false);
        quitBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        quitBtn.addActionListener(e -> quitGameToMenu());
        actionBtnGrid.add(quitBtn);

        gbc.gridy = 3;
        gbc.weighty = 0.2;
        rightSidePanel.add(actionBtnGrid, gbc);

        bodyPanel.add(rightSidePanel);
        mainPanel.add(bodyPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    // ═══════════════════════════════════════════════════════════
    //  Game Logic Interactions
    // ═══════════════════════════════════════════════════════════

    private void startNewRound() {
        // Prepare Caller
        caller = new BingoCaller();
        isAutoCallActive = false;
        autoCallTimer.stop();
        timerRemainingMs = TIMER_DURATION_MS;

        // Create CPU card randomly
        cpuPlayer.newCard();

        // If human card was not customized, generate it randomly
        if (!isCustomMode) {
            humanPlayer.newCard();
        } else {
            // If custom mode, reset marks on existing card (keeping numbers custom)
            humanPlayer.getCard().resetMarks();
        }

        // Initialize UI Elements
        roundLabel.setText("ROUND " + roundNumber);
        scoreLabel.setText(String.format("Score: %s %d | %s %d",
                humanPlayer.getName(), humanPlayer.getScore(),
                cpuPlayer.getName(), cpuPlayer.getScore()));

        callBallLabel.setText("--");
        timerProgressBar.setValue(TIMER_DURATION_MS);
        statusLogLabel.setText("Ready! Press Draw or Start Auto-Play.");
        statusLogLabel.setForeground(TEXT_MUTED);

        historyListModel.clear();
        autoPlayToggleButton.setText("START AUTO-PLAY");
        autoPlayToggleButton.setBackground(ACCENT_BLUE);
        autoPlayToggleButton.setForeground(Color.BLACK);
        callNextButton.setEnabled(true);

        // Draw cards to GUI panels
        updateCardDisplays();

        // Switch to Game Screen
        cardLayout.show(mainContainer, "GAMEPLAY");
    }

    private void updateCardDisplays() {
        BingoCard hCard = humanPlayer.getCard();
        BingoCard cCard = cpuPlayer.getCard();

        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                // Human card button rendering
                if (r == 2 && c == 2) {
                    humanCardButtons[r][c].setText("FREE");
                    humanCardButtons[r][c].setBackground(COLOR_MAGENTA);
                    humanCardButtons[r][c].setForeground(Color.BLACK);
                    humanCardButtons[r][c].setEnabled(false);
                } else {
                    int val = hCard.getNumber(r, c);
                    humanCardButtons[r][c].setText(String.valueOf(val));
                    humanCardButtons[r][c].setEnabled(true);

                    if (hCard.isMarked(r, c)) {
                        humanCardButtons[r][c].setBackground(COLOR_GREEN);
                        humanCardButtons[r][c].setForeground(Color.BLACK);
                    } else {
                        humanCardButtons[r][c].setBackground(BG_CELL);
                        humanCardButtons[r][c].setForeground(Color.BLACK);
                    }
                }

                // CPU mini card status cell rendering
                if (r == 2 && c == 2) {
                    cpuCardMiniCells[r][c].setBackground(COLOR_MAGENTA);
                } else if (cCard.isMarked(r, c)) {
                    cpuCardMiniCells[r][c].setBackground(COLOR_GREEN);
                } else {
                    cpuCardMiniCells[r][c].setBackground(BG_CELL);
                }
            }
        }
    }

    private void toggleAutoPlay() {
        isAutoCallActive = !isAutoCallActive;
        if (isAutoCallActive) {
            autoPlayToggleButton.setText("PAUSE AUTO-PLAY");
            autoPlayToggleButton.setBackground(COLOR_RED);
            autoPlayToggleButton.setForeground(Color.BLACK);
            callNextButton.setEnabled(false);
            autoCallTimer.start();
        } else {
            autoPlayToggleButton.setText("START AUTO-PLAY");
            autoPlayToggleButton.setBackground(ACCENT_BLUE);
            autoPlayToggleButton.setForeground(Color.BLACK);
            callNextButton.setEnabled(true);
            autoCallTimer.stop();
        }
    }

    private void drawNextNumber() {
        if (!caller.hasMore()) {
            endRound(null); // Draw
            return;
        }

        // Restart timer countdown
        timerRemainingMs = TIMER_DURATION_MS;
        timerProgressBar.setValue(TIMER_DURATION_MS);

        int drawn = caller.callNext();
        String letter = BingoCard.getLetterForNumber(drawn);
        String text = letter + "-" + drawn;

        // Set draw output
        callBallLabel.setText(text);
        historyListModel.insertElementAt(text, 0);

        // CPU automatic marking
        cpuPlayer.getCard().markNumber(drawn);

        // Refresh CPU display
        updateCardDisplays();

        // Update Log
        statusLogLabel.setText("Drawn: " + text + ". Mark your card if you have it!");
        statusLogLabel.setForeground(TEXT_PRIMARY);

        // Check if CPU won immediately
        checkWinStates();
    }

    private void handleCardButtonClick(int r, int c) {
        if (r == 2 && c == 2) return; // FREE is pre-marked

        BingoCard hCard = humanPlayer.getCard();
        if (hCard.isMarked(r, c)) return; // Already marked

        int cellVal = hCard.getNumber(r, c);
        List<Integer> drawnList = caller.getCalledNumbers();

        if (drawnList.contains(cellVal)) {
            // Correct mark!
            hCard.markNumber(cellVal);
            humanCardButtons[r][c].setBackground(COLOR_GREEN);
            humanCardButtons[r][c].setForeground(Color.BLACK);
            statusLogLabel.setText("Successfully marked " + cellVal + "!");
            statusLogLabel.setForeground(COLOR_GREEN);

            // Check if human won
            checkWinStates();
        } else {
            // Incorrect mark attempt
            JButton btn = humanCardButtons[r][c];
            btn.setBackground(COLOR_RED);
            btn.setForeground(Color.BLACK);
            statusLogLabel.setText(cellVal + " has not been drawn yet!");
            statusLogLabel.setForeground(COLOR_RED);

            // Brief visual flash error reset timer
            Timer flashTimer = new Timer(300, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (!hCard.isMarked(r, c)) {
                        btn.setBackground(BG_CELL);
                        btn.setForeground(Color.BLACK);
                    }
                }
            });
            flashTimer.setRepeats(false);
            flashTimer.start();
        }
    }

    private void checkWinStates() {
        boolean humanWon = humanPlayer.getCard().checkWin();
        boolean cpuWon = cpuPlayer.getCard().checkWin();

        if (humanWon || cpuWon) {
            autoCallTimer.stop();
            isAutoCallActive = false;

            if (humanWon && cpuWon) {
                humanPlayer.addWin();
                cpuPlayer.addWin();
                endRound("It's a TIE!");
            } else if (humanWon) {
                humanPlayer.addWin();
                endRound(humanPlayer.getName() + " wins the round!");
            } else {
                cpuPlayer.addWin();
                endRound(cpuPlayer.getName() + " wins the round!");
            }
        }
    }

    private void endRound(String winnerMsg) {
        updateCardDisplays();

        // Popup Announcement
        String title = "Round Over!";
        String message;
        if (winnerMsg == null) {
            message = "All 75 numbers called without a line completed. It's a draw!";
        } else {
            message = winnerMsg;
        }

        // Show Scoreboard in dialog
        message += String.format("\n\nCurrent Scores:\n%s: %d win(s)\n%s: %d win(s)",
                humanPlayer.getName(), humanPlayer.getScore(),
                cpuPlayer.getName(), cpuPlayer.getScore());

        Object[] options = {"Play Next Round", "Exit to Menu"};
        int selection = JOptionPane.showOptionDialog(frame, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (selection == JOptionPane.YES_OPTION) {
            roundNumber++;
            startNewRound();
        } else {
            quitGameToMenu();
        }
    }

    private void quitGameToMenu() {
        autoCallTimer.stop();
        isAutoCallActive = false;
        roundNumber = 1;
        cardLayout.show(mainContainer, "WELCOME");
    }
}
