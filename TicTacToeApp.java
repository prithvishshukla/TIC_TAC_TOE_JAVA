/*
 * TicTacToeApp.java — Deluxe Swing Version
 *
 * Features:
 * - Colorful neon-dark UI
 * - Login/Register system
 * - Persistent Scoreboard
 * - Single-file runnable
 * - Play vs AI (Easy/Medium/Hard)
 * - Play 2 Player (local)
 * - Restart, Save/Load, Highlight Win
 *
 * Compile: javac TicTacToeApp.java
 * Run:     java TicTacToeApp
 *
 * Files created:
 *   users.txt
 *   scoreboard.txt
 *   savedgame.txt
 */

/*
 * GUI layout map (high-level)
 * - MenuPanel     : Main Menu screen (title + buttons + footer)
 * - LoginPanel    : Login / Register card (username input, register/login/back)
 * - GamePanel     : Play screen (top info bar, 3x3 board, bottom controls)
 * - ScoreboardPanel: Score table view (JTable showing wins/losses/draws)
 *
 * Each panel is added to a CardLayout inside AppFrame so the app switches
 * between panels quickly without creating new windows. Look for the class
 * named after each area to read its layout and behavior.
 */

import javax.swing.*;

import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.util.List;
import java.util.ArrayList;

import java.util.Random;


public class TicTacToeApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Ensure necessary files exist before starting
            UserManager.ensureFilesExist();
            AppFrame frame = new AppFrame();
            frame.setVisible(true);
        });
    }

    /**
     * AppFrame is the main window of the application. It uses a CardLayout to manage
     * and switch between different panels like the main menu, game screen, etc.
     */
    static class AppFrame extends JFrame {
        private final CardLayout cardLayout = new CardLayout();
        private final JPanel mainPanel = new JPanel(cardLayout);
        private final GamePanel gamePanel;
        private final MenuPanel menuPanel;
        private final LoginPanel loginPanel;
        private final ScoreboardPanel scoreboardPanel;

        private String currentUser = "Guest";
        private GameMode currentMode = GameMode.VS_AI;
        private AIDifficulty currentDifficulty = AIDifficulty.HARD;

        public AppFrame() {
            setTitle("Tic Tac Toe Deluxe");
            setSize(800, 600);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setResizable(false);

            menuPanel = new MenuPanel(this);
            gamePanel = new GamePanel(this);
            loginPanel = new LoginPanel(this);
            scoreboardPanel = new ScoreboardPanel(this);

            mainPanel.add(menuPanel, "Menu");
            mainPanel.add(gamePanel, "Game");
            mainPanel.add(loginPanel, "Login");
            mainPanel.add(scoreboardPanel, "Scoreboard");

            add(mainPanel);
            cardLayout.show(mainPanel, "Menu");
        }

        public void showMenu() {
            cardLayout.show(mainPanel, "Menu");
        }

        public void showLogin() {
            cardLayout.show(mainPanel, "Login");
        }

        public void showGame(GameMode mode, AIDifficulty difficulty) {
            this.currentMode = mode;
            this.currentDifficulty = difficulty;
            gamePanel.startNewGame(mode, difficulty);
            cardLayout.show(mainPanel, "Game");
        }

        public void showScoreboard() {
            scoreboardPanel.refreshScores();
            cardLayout.show(mainPanel, "Scoreboard");
        }

        public String getCurrentUser() {
            return currentUser;
        }

        public void setCurrentUser(String username) {
            this.currentUser = username;
        }

        public GameMode getCurrentGameMode() {
            return currentMode;
        }

        public AIDifficulty getCurrentDifficulty() {
            return currentDifficulty;
        }
    }

    // --- UI Panels ---

    /**
     * MenuPanel displays the main menu with options to start a game, log in,
     * view scores, or exit. It features a custom gradient background and styled buttons.
     */
    // --- Main Menu (Top-level landing screen) ---
    // Purpose: central title, primary navigation buttons, and footer.
    // Key area to edit for visual tweaks to main menu layout and spacing.
    static class MenuPanel extends JPanel {
        private final AppFrame parentFrame;

        public MenuPanel(AppFrame parentFrame) {
            this.parentFrame = parentFrame;
            setLayout(new GridBagLayout()); // Main panel uses GridBagLayout to center the content

            // Content panel that holds all the UI elements
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setOpaque(false);

            // NOTE: the title label is intentionally padded and uses GlowingTextUI.
            // If letters appear clipped, increase the EmptyBorder's top/left/right values
            // or lower the glowSize passed into GlowingTextUI.

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridwidth = GridBagConstraints.REMAINDER;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 0, 10, 0);

            // Title
            JLabel title = new JLabel("Tic Tac Toe Deluxe", SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 48));
            title.setForeground(Color.WHITE);
            // add some extra internal padding so glow is not clipped
            title.setBorder(new EmptyBorder(30, 20, 20, 20));
            title.setUI(new GlowingTextUI(new Color(0, 255, 255, 150), 10));
            gbc.insets = new Insets(0, 0, 40, 0);
            contentPanel.add(title, gbc);

            // Buttons
            // Each button is a NeonButton (rounded, hover effect).
            // To change button size or spacing, modify NeonButton or gbc.insets here.
            gbc.insets = new Insets(10, 0, 10, 0); // Reset insets for buttons
            contentPanel.add(createStyledButton("Play as Guest", e -> {
                parentFrame.setCurrentUser("Guest");
                showDifficultySelection();
            }), gbc);
            contentPanel.add(createStyledButton("Play vs AI", e -> showDifficultySelection()), gbc);
            contentPanel.add(createStyledButton("Play 2 Player", e -> parentFrame.showGame(GameMode.VS_PLAYER, AIDifficulty.NONE)), gbc);
            contentPanel.add(createStyledButton("Login / Register", e -> parentFrame.showLogin()), gbc);
            contentPanel.add(createStyledButton("View Scoreboard", e -> parentFrame.showScoreboard()), gbc);
            contentPanel.add(createStyledButton("Exit", e -> System.exit(0)), gbc);

            // Footer
            JLabel footer = new JLabel("Designed with ❤️ in Java Swing", SwingConstants.CENTER);
            footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
            footer.setForeground(Color.GRAY);
            gbc.insets = new Insets(30, 0, 0, 0);
            contentPanel.add(footer, gbc);

            // Add the content panel to the main panel, which will center it
            GridBagConstraints gbcMain = new GridBagConstraints();
            gbcMain.gridx = 0;
            gbcMain.gridy = 0;
            gbcMain.weightx = 1.0;
            gbcMain.weighty = 1.0; // give vertical weight so content is centered
            gbcMain.anchor = GridBagConstraints.CENTER;
            gbcMain.fill = GridBagConstraints.NONE;
            add(contentPanel, gbcMain);
        }

        private void showDifficultySelection() {
            Object[] options = {"Easy", "Medium", "Hard"};
            
            // Custom styled dialog
            UIManager.put("OptionPane.background", new Color(0x1b1b2f));
            UIManager.put("Panel.background", new Color(0x1b1b2f));
            UIManager.put("OptionPane.messageForeground", Color.WHITE);
            UIManager.put("Button.background", new Color(0x3b3b5c));
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.font", new Font("SansSerif", Font.BOLD, 14));

            int choice = JOptionPane.showOptionDialog(parentFrame,
                    "Select AI Difficulty",
                    "Choose Difficulty",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[2]);

            // Reset UIManager defaults
            UIManager.put("OptionPane.background", null);
            UIManager.put("Panel.background", null);
            UIManager.put("OptionPane.messageForeground", null);
            UIManager.put("Button.background", null);
            UIManager.put("Button.foreground", null);
            UIManager.put("Button.font", null);

            if (choice != JOptionPane.CLOSED_OPTION) {
                AIDifficulty selectedDifficulty;
                switch (choice) {
                    case 0:
                        selectedDifficulty = AIDifficulty.EASY;
                        break;
                    case 1:
                        selectedDifficulty = AIDifficulty.MEDIUM;
                        break;
                    case 2:
                    default:
                        selectedDifficulty = AIDifficulty.HARD;
                        break;
                }
                parentFrame.showGame(GameMode.VS_AI, selectedDifficulty);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(0x1b1b2f), 0, getHeight(), new Color(0x302b63));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        private JButton createStyledButton(String text, ActionListener action) {
            JButton button = new NeonButton(text);
            button.addActionListener(action);
            return button;
        }
    }

    /**
     * LoginPanel provides a UI for users to register a new username or log in with an
     * existing one. User data is stored in a plain text file.
     */
    static class LoginPanel extends JPanel {
        private final AppFrame parentFrame;
        private final JTextField usernameField;

        public LoginPanel(AppFrame parentFrame) {
            this.parentFrame = parentFrame;
            setLayout(new GridBagLayout());

            JPanel formPanel = new JPanel(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(new Color(0, 0, 0, 100));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                    g2d.setColor(new Color(0x5865f2, true));
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                }
            };
            formPanel.setOpaque(false);
            formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridwidth = GridBagConstraints.REMAINDER;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(10, 0, 10, 0);

            // Login panel title (uses GlowingTextUI for consistent glow effect)
            JLabel title = new JLabel("Login / Register", SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 26));
            title.setForeground(Color.WHITE);
            title.setUI(new GlowingTextUI(new Color(0, 255, 255, 120), 8));
            formPanel.add(title, gbc);

            usernameField = new StyledTextField("Enter username");
            formPanel.add(usernameField, gbc);

            JButton registerButton = new NeonButton("Register");
            registerButton.addActionListener(e -> register());
            formPanel.add(registerButton, gbc);

            JButton loginButton = new NeonButton("Login");
            loginButton.addActionListener(e -> login());
            formPanel.add(loginButton, gbc);

            JButton backButton = new NeonButton("Back to Menu");
            backButton.addActionListener(e -> parentFrame.showMenu());
            gbc.insets = new Insets(20, 0, 0, 0);
            formPanel.add(backButton, gbc);

            add(formPanel);
        }

        private void register() {
            String username = usernameField.getText().trim();
            if (username.isEmpty() || username.equals("Enter username")) {
                JOptionPane.showMessageDialog(this, "Username cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (UserManager.userExists(username)) {
                JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                UserManager.registerUser(username);
                JOptionPane.showMessageDialog(this, "User '" + username + "' registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        private void login() {
            String username = usernameField.getText().trim();
            if (UserManager.userExists(username)) {
                parentFrame.setCurrentUser(username);
                JOptionPane.showMessageDialog(this, "Welcome, " + username + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                parentFrame.showMenu();
            } else {
                JOptionPane.showMessageDialog(this, "Username not found. Please register first.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(0x23243a), 0, getHeight(), new Color(0x141421));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    /**
     * GamePanel is where the Tic Tac Toe game is played. It includes the 3x3 board,
     * info bars, and controls for the game. It handles both player vs player and
     * player vs AI modes.
     */
    static class GamePanel extends JPanel {
        private final AppFrame parentFrame;
        private final JButton[] boardButtons = new JButton[9];
        private final JLabel statusLabel;
        private final JLabel infoLabel;
        private String currentPlayer;
        private boolean isGameOver;
        private GameMode gameMode;
        private AIDifficulty aiDifficulty;
        private int movesCount;
        private final Color colorX = new Color(0x00d4ff);
        private final Color colorO = new Color(0xff80c0);

        public GamePanel(AppFrame parentFrame) {
            this.parentFrame = parentFrame;
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(10, 10, 10, 10));

            // Top info bar: shows user, mode/difficulty and move count
            // Top Info Bar
            infoLabel = new JLabel("", SwingConstants.CENTER);
            infoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            infoLabel.setForeground(Color.WHITE);
            add(infoLabel, BorderLayout.NORTH);

            // Game Board
            // Board panel: 3x3 grid where each cell is a BoardButton
            // To adjust spacing between cells, change the GridLayout gaps (8,8)
            JPanel boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));
            boardPanel.setOpaque(false);
            for (int i = 0; i < 9; i++) {
                boardButtons[i] = new BoardButton();
                final int index = i;
                boardButtons[i].addActionListener(e -> onBoardButtonClick(index));
                boardPanel.add(boardButtons[i]);
            }
            add(boardPanel, BorderLayout.CENTER);

            // Bottom Control Bar
            JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
            bottomPanel.setOpaque(false);

            statusLabel = new JLabel("Your turn: X", SwingConstants.CENTER);
            statusLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
            bottomPanel.add(statusLabel, BorderLayout.NORTH);

            JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            buttonBar.setOpaque(false);
            buttonBar.add(createControlButton("Restart Game", e -> startNewGame(gameMode, aiDifficulty)));
            buttonBar.add(createControlButton("Back to Menu", e -> parentFrame.showMenu()));
            buttonBar.add(createControlButton("Save Game", e -> saveGame()));
            buttonBar.add(createControlButton("Load Game", e -> loadGame()));
            bottomPanel.add(buttonBar, BorderLayout.CENTER);

            add(bottomPanel, BorderLayout.SOUTH);
        }

        public void startNewGame(GameMode mode, AIDifficulty difficulty) {
            this.gameMode = mode;
            this.aiDifficulty = difficulty;
            this.currentPlayer = "X";
            this.isGameOver = false;
            this.movesCount = 0;

            for (JButton button : boardButtons) {
                button.setText("");
                button.setEnabled(true);
                button.setBackground(new Color(0x3b3b5c));
            }
            updateInfoLabel();
            updateStatusLabel();
        }

        private void onBoardButtonClick(int index) {
            if (isGameOver || !boardButtons[index].getText().isEmpty()) {
                return;
            }

            boardButtons[index].setText(currentPlayer);
            boardButtons[index].setForeground(currentPlayer.equals("X") ? colorX : colorO);
            movesCount++;
            updateInfoLabel();

            if (checkForWin()) {
                endGame(currentPlayer + " wins!");
                if (!parentFrame.getCurrentUser().equals("Guest")) {
                    UserManager.updateScore(parentFrame.getCurrentUser(), currentPlayer.equals("X") ? "win" : "loss");
                }
            } else if (movesCount == 9) {
                endGame("It's a draw!");
                if (!parentFrame.getCurrentUser().equals("Guest")) {
                    UserManager.updateScore(parentFrame.getCurrentUser(), "draw");
                }
            } else {
                switchPlayer();
            }
        }

        private void switchPlayer() {
            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
            updateStatusLabel();

            if (gameMode == GameMode.VS_AI && currentPlayer.equals("O")) {
                makeAIMove();
            }
        }

        private void makeAIMove() {
            setBoardEnabled(false);
            statusLabel.setText("AI is thinking...");
            statusLabel.setForeground(colorO);

            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    Thread.sleep(500); // Simulate thinking
                    return AI.findBestMove(getBoardState(), aiDifficulty);
                }

                @Override
                protected void done() {
                    try {
                        int bestMove = get();
                        if (bestMove != -1) {
                            onBoardButtonClick(bestMove);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        if (!isGameOver) {
                            setBoardEnabled(true);
                        }
                    }
                }
            }.execute();
        }

        private boolean checkForWin() {
            String[] board = getBoardState();
            int[][] winConditions = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // rows
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // columns
                {0, 4, 8}, {2, 4, 6}  // diagonals
            };

            for (int[] condition : winConditions) {
                if (!board[condition[0]].isEmpty() &&
                    board[condition[0]].equals(board[condition[1]]) &&
                    board[condition[1]].equals(board[condition[2]])) {
                    
                    highlightWinningCells(condition);
                    return true;
                }
            }
            return false;
        }
        
        private void highlightWinningCells(int[] cells) {
            Color winColor = new Color(0xFFD700); // Gold
            for (int cell : cells) {
                boardButtons[cell].setBackground(winColor);
            }
        }

        private void endGame(String message) {
            isGameOver = true;
            setBoardEnabled(false);
            statusLabel.setText(message);
            statusLabel.setForeground(Color.WHITE);

            String title = "Game Over";
            String dialogMessage;
            if (message.contains("wins")) {
                dialogMessage = (gameMode == GameMode.VS_AI && currentPlayer.equals("O")) ? "AI wins 😞" : "You win 🎉";
            } else {
                dialogMessage = "It's a draw 🤝";
            }

            Object[] options = {"Play Again", "Return to Menu"};
            int choice = JOptionPane.showOptionDialog(this, dialogMessage, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

            if (choice == JOptionPane.YES_OPTION) {
                startNewGame(gameMode, aiDifficulty);
            } else {
                parentFrame.showMenu();
            }
        }

        private void saveGame() {
            if (isGameOver) {
                JOptionPane.showMessageDialog(this, "Cannot save a completed game.", "Save Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("savedgame.txt"))) {
                for (JButton button : boardButtons) {
                    writer.write(button.getText().isEmpty() ? "-" : button.getText());
                    writer.newLine();
                }
                writer.write(currentPlayer);
                writer.newLine();
                JOptionPane.showMessageDialog(this, "Game saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving game: " + e.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void loadGame() {
            try (BufferedReader reader = new BufferedReader(new FileReader("savedgame.txt"))) {
                startNewGame(parentFrame.getCurrentGameMode(), parentFrame.getCurrentDifficulty()); // Reset state first
                movesCount = 0;
                for (int i = 0; i < 9; i++) {
                    String mark = reader.readLine();
                    if (!mark.equals("-")) {
                        boardButtons[i].setText(mark);
                        boardButtons[i].setForeground(mark.equals("X") ? colorX : colorO);
                        movesCount++;
                    }
                }
                currentPlayer = reader.readLine();
                updateInfoLabel();
                updateStatusLabel();
                isGameOver = false;
                setBoardEnabled(true);
                JOptionPane.showMessageDialog(this, "Game loaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "No saved game found or error loading.", "Load Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private String[] getBoardState() {
            String[] state = new String[9];
            for (int i = 0; i < 9; i++) {
                state[i] = boardButtons[i].getText();
            }
            return state;
        }

        private void setBoardEnabled(boolean enabled) {
            for (JButton button : boardButtons) {
                button.setEnabled(enabled);
            }
        }

        private void updateStatusLabel() {
            if (isGameOver) return;
            statusLabel.setText("Turn: " + currentPlayer);
            statusLabel.setForeground(currentPlayer.equals("X") ? colorX : colorO);
        }

        private void updateInfoLabel() {
            String modeStr = gameMode == GameMode.VS_AI ? "vs AI (" + aiDifficulty.name() + ")" : "2 Player";
            infoLabel.setText(String.format("User: %s | Mode: %s | Moves: %d/9",
                parentFrame.getCurrentUser(), modeStr, movesCount));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(0x0f0c29), 0, getHeight(), new Color(0x302b63));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        private JButton createControlButton(String text, ActionListener action) {
            JButton button = new NeonButton(text);
            button.setFont(new Font("SansSerif", Font.BOLD, 14));
            button.setPreferredSize(new Dimension(150, 40));
            button.addActionListener(action);
            return button;
        }
    }

    /**
     * ScoreboardPanel displays game statistics (wins, losses, draws) for all
     * registered users in a styled JTable.
     */
    static class ScoreboardPanel extends JPanel {
        private final AppFrame parentFrame;
        private final DefaultTableModel tableModel;

        public ScoreboardPanel(AppFrame parentFrame) {
            this.parentFrame = parentFrame;
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(20, 20, 20, 20));

            // Scoreboard title and table. The table reads data from scoreboard.txt
            JLabel title = new JLabel("Scoreboard", SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 36));
            title.setForeground(Color.WHITE);
            title.setUI(new GlowingTextUI(new Color(0, 255, 255, 120), 8));
            add(title, BorderLayout.NORTH);

            tableModel = new DefaultTableModel(new String[]{"Username", "Wins", "Losses", "Draws"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            JTable table = new JTable(tableModel);
            styleTable(table);

            JScrollPane scrollPane = new JScrollPane(table);
            styleScrollPane(scrollPane);
            add(scrollPane, BorderLayout.CENTER);

            JButton backButton = new NeonButton("Back to Menu");
            backButton.addActionListener(e -> parentFrame.showMenu());
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            buttonPanel.setOpaque(false);
            buttonPanel.add(backButton);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void styleTable(JTable table) {
            table.setFillsViewportHeight(true);
            table.setBackground(new Color(0x2a2a4d));
            table.setForeground(Color.WHITE);
            table.setGridColor(new Color(0x3b3b5c));
            table.setFont(new Font("SansSerif", Font.PLAIN, 16));
            table.setRowHeight(30);
            table.setSelectionBackground(new Color(0x5865f2));
            table.setSelectionForeground(Color.WHITE);

            JTableHeader header = table.getTableHeader();
            header.setBackground(new Color(0x1b1b2f));
            header.setForeground(new Color(0x00d4ff));
            header.setFont(new Font("SansSerif", Font.BOLD, 18));
            header.setBorder(BorderFactory.createLineBorder(new Color(0x3b3b5c)));

            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            for (int i = 0; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        private void styleScrollPane(JScrollPane scrollPane) {
            scrollPane.getViewport().setBackground(new Color(0x2a2a4d));
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0x00d4ff), 2));
            scrollPane.setOpaque(false);
        }

        public void refreshScores() {
            tableModel.setRowCount(0); // Clear existing data
            List<String[]> scores = UserManager.getAllScores();
            for (String[] scoreData : scores) {
                tableModel.addRow(scoreData);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(0x1b1b2f), 0, getHeight(), new Color(0x302b63));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // --- Game Logic & Data Management ---

    enum GameMode { VS_AI, VS_PLAYER }
    enum AIDifficulty { EASY, MEDIUM, HARD, NONE }

    /**
     * AI class implements the logic for the computer opponent using the minimax algorithm.
     * It supports multiple difficulty levels.
     */
    static class AI {
        public static int findBestMove(String[] board, AIDifficulty difficulty) {
            switch (difficulty) {
                case EASY:
                    return findRandomMove(board);
                case MEDIUM:
                    return minimax(board, 0, true, 3).index; // Depth limit
                case HARD:
                default:
                    return minimax(board, 0, true, -1).index; // Full depth
            }
        }

        private static int findRandomMove(String[] board) {
            List<Integer> emptySpots = new ArrayList<>();
            for (int i = 0; i < board.length; i++) {
                if (board[i].isEmpty()) {
                    emptySpots.add(i);
                }
            }
            if (emptySpots.isEmpty()) return -1;
            return emptySpots.get(new Random().nextInt(emptySpots.size()));
        }

        private static Move minimax(String[] newBoard, int depth, boolean isMaximizing, int depthLimit) {
            String result = checkWinner(newBoard);
            if (result != null) {
                if (result.equals("O")) return new Move(10 - depth);
                if (result.equals("X")) return new Move(-10 + depth);
                if (result.equals("draw")) return new Move(0);
            }

            if (depthLimit != -1 && depth >= depthLimit) {
                return new Move(0); // Return neutral score at depth limit
            }

            List<Integer> emptySpots = getEmptySpots(newBoard);
            List<Move> moves = new ArrayList<>();

            for (int spot : emptySpots) {
                Move move = new Move();
                move.index = spot;
                newBoard[spot] = isMaximizing ? "O" : "X";

                Move nextMove = minimax(newBoard, depth + 1, !isMaximizing, depthLimit);
                move.score = nextMove.score;

                newBoard[spot] = ""; // Revert move
                moves.add(move);
            }

            Move bestMove = null;
            if (isMaximizing) {
                int bestScore = Integer.MIN_VALUE;
                for (Move move : moves) {
                    if (move.score > bestScore) {
                        bestScore = move.score;
                        bestMove = move;
                    }
                }
            } else {
                int bestScore = Integer.MAX_VALUE;
                for (Move move : moves) {
                    if (move.score < bestScore) {
                        bestScore = move.score;
                        bestMove = move;
                    }
                }
            }
            return bestMove;
        }

        private static List<Integer> getEmptySpots(String[] board) {
            List<Integer> spots = new ArrayList<>();
            for (int i = 0; i < board.length; i++) {
                if (board[i].isEmpty()) {
                    spots.add(i);
                }
            }
            return spots;
        }

        private static String checkWinner(String[] board) {
            int[][] winConditions = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
            };
            for (int[] condition : winConditions) {
                if (!board[condition[0]].isEmpty() &&
                    board[condition[0]].equals(board[condition[1]]) &&
                    board[condition[1]].equals(board[condition[2]])) {
                    return board[condition[0]];
                }
            }
            if (getEmptySpots(board).isEmpty()) {
                return "draw";
            }
            return null;
        }

        static class Move {
            int index;
            int score;

            Move() {}
            Move(int score) { this.score = score; }
        }
    }

    /**
     * UserManager handles all file I/O for user registration and scorekeeping.
     * It reads from and writes to `users.txt` and `scoreboard.txt`.
     */
    static class UserManager {
        private static final String USERS_FILE = "users.txt";
        private static final String SCOREBOARD_FILE = "scoreboard.txt";
        private static final String SAVEGAME_FILE = "savedgame.txt";

        public static void ensureFilesExist() {
            createFileIfNotExists(USERS_FILE);
            createFileIfNotExists(SCOREBOARD_FILE);
            createFileIfNotExists(SAVEGAME_FILE);
        }

        private static void createFileIfNotExists(String filename) {
            File file = new File(filename);
            if (!file.exists()) {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        public static boolean userExists(String username) {
            try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().equals(username)) {
                        return true;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return false;
        }

        public static void registerUser(String username) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
                writer.write(username);
                writer.newLine();
            } catch (IOException e) {
                e.printStackTrace();
            }
            // Also add to scoreboard with 0 stats
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCOREBOARD_FILE, true))) {
                writer.write(String.format("%s|0|0|0", username));
                writer.newLine();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public static void updateScore(String username, String result) {
            File inputFile = new File(SCOREBOARD_FILE);
            File tempFile = new File("scoreboard.tmp");
            boolean updated = false;

            try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                 BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

                String currentLine;
                while ((currentLine = reader.readLine()) != null) {
                    String[] parts = currentLine.split("\\|");
                    if (parts[0].equals(username)) {
                        int wins = Integer.parseInt(parts[1]);
                        int losses = Integer.parseInt(parts[2]);
                        int draws = Integer.parseInt(parts[3]);

                        if ("win".equals(result)) wins++;
                        else if ("loss".equals(result)) losses++;
                        else if ("draw".equals(result)) draws++;

                        writer.write(String.format("%s|%d|%d|%d%n", username, wins, losses, draws));
                        updated = true;
                    } else {
                        writer.write(currentLine + System.lineSeparator());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            if (updated) {
                inputFile.delete();
                tempFile.renameTo(inputFile);
            }
        }

        public static List<String[]> getAllScores() {
            List<String[]> scores = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(SCOREBOARD_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    scores.add(line.split("\\|"));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return scores;
        }
    }

    // --- Custom Swing Components ---

    /**
     * A custom JButton with a neon-inspired look and feel, including rounded corners
     * and a hover effect.
     */
    static class NeonButton extends JButton {
        private boolean isHovered = false;
        private final Color defaultColor = new Color(0x3b3b5c);
        private final Color hoverColor = new Color(0x5865f2);
        private final Color borderColor = new Color(0x00d4ff, true);

        public NeonButton(String text) {
            super(text);
            setFont(new Font("SansSerif", Font.BOLD, 18));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setPreferredSize(new Dimension(250, 50));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background
            // Button background: dark by default, bright when hovered
            g2d.setColor(isHovered ? hoverColor : defaultColor);
            g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

            // Border
            // Neon border color (cyan)
            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 18, 18));

            g2d.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A custom JButton for the game board cells.
     */
    static class BoardButton extends JButton {
        private boolean isHovered = false;

        public BoardButton() {
            setFont(new Font("SansSerif", Font.BOLD, 48));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBackground(new Color(0x3b3b5c));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled() && getText().isEmpty()) {
                        isHovered = true;
                        repaint();
                    }
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isHovered && getText().isEmpty()) {
                g2d.setColor(new Color(0x5865f2));
            } else {
                g2d.setColor(getBackground());
            }
            g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
            
            g2d.setColor(new Color(0x2a2a4d));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 13, 13));

            g2d.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A custom JTextField with placeholder text functionality and a modern, rounded look.
     */
    static class StyledTextField extends JTextField {
        private final String placeholder;

        public StyledTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(new Font("SansSerif", Font.BOLD, 16));
            setBackground(new Color(0x3b3b5c));
            setForeground(Color.WHITE);
            setCaretColor(Color.CYAN);
            setBorder(new EmptyBorder(10, 15, 10, 15));
            setOpaque(false);

            // Note: placeholder text is initially shown in gray. To change placeholder
            // behavior, edit focusGained/focusLost above.

            addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (getText().equals(placeholder)) {
                        setText("");
                        setForeground(Color.WHITE);
                    }
                }
                @Override
                public void focusLost(FocusEvent e) {
                    if (getText().isEmpty()) {
                        setForeground(Color.GRAY);
                        setText(placeholder);
                    }
                }
            });
            // Initial placeholder setup
            setForeground(Color.GRAY);
            setText(placeholder);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            super.paintComponent(g);
            g2d.dispose();
        }
    }

    /**
     * A custom LabelUI to create a glowing effect for text.
     */
    static class GlowingTextUI extends javax.swing.plaf.basic.BasicLabelUI {
        private final Color glowColor;
        private final int glowSize;

        public GlowingTextUI(Color glowColor, int glowSize) {
            this.glowColor = glowColor;
            this.glowSize = glowSize;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            FontMetrics fm = c.getFontMetrics(c.getFont());
            String text = ((JLabel) c).getText();
            Insets in = c.getInsets();

            // calculate x/y inside the component while respecting insets
            int availW = c.getWidth() - in.left - in.right;
            int x = in.left + Math.max(0, (availW - fm.stringWidth(text)) / 2);
            int availH = c.getHeight() - in.top - in.bottom;
            int y = in.top + (availH + fm.getAscent()) / 2 - fm.getDescent();

            // Draw glow
            g2d.setColor(glowColor);
            for (int i = -glowSize; i <= glowSize; i++) {
                for (int j = -glowSize; j <= glowSize; j++) {
                    if (i * i + j * j <= glowSize * glowSize) {
                        g2d.drawString(text, x + i, y + j);
                    }
                }
            }

            // Draw original text
            g2d.setColor(c.getForeground());
            g2d.drawString(text, x, y);
            g2d.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            FontMetrics fm = c.getFontMetrics(c.getFont());
            String text = ((JLabel) c).getText();
            Insets in = c.getInsets();
            int w = fm.stringWidth(text) + glowSize * 4 + in.left + in.right;
            int h = fm.getHeight() + glowSize * 4 + in.top + in.bottom;
            // Return a slightly larger preferred size so the glow has room and
            // the layout manager doesn't clip the rendered effect.
            return new Dimension(w, h);
        }
    }
}
