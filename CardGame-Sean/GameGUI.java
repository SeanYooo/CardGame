/**
    This class runs the card game with a GUI. It shows the cards, battle log, tokens, and game buttons. 
    It uses the same GameMaster as the console version, so the rules stay the same. 
    It also deals the starting cards one at a time using a timer.

    @author Sean Michael S. Caguiwa
    @version November 23, 2026
*/

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;
import javax.sound.sampled.*;

public class GameGUI extends JFrame {

    // Layout panels
    private JPanel mainPanel;
    private JPanel sidebarPanel;
    private JPanel opponentPanel;
    private JPanel playerPanel;
    private JPanel opponentSlots;
    private JPanel playerSlots;

    // Card display (5 slots per player)
    private JLabel[] opponentCardLabels = new JLabel[5];
    private JLabel[] playerCardLabels = new JLabel[5];

    // Battle log
    private JTextArea battleLog;
    private JScrollPane logScrollPane;

    // Control buttons
    private JButton attackButton;
    private JButton swapButton;
    private JButton newGameButton;

    // Token displays
    private JLabel opponentTokenLabel;
    private JLabel playerTokenLabel;

    // Game state
    private Player player1;
    private Player player2;
    private GameMaster gameMaster;

    // Game options
    private boolean isRandomDeal = false;
    private boolean useFileDeck = false;

    // Card slot size
    private static final int CARD_WIDTH = 110;
    private static final int CARD_HEIGHT = 155;

    // Fonts
    private static final Font MAIN_FONT = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 11);
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font LOG_FONT = new Font("Monospaced", Font.PLAIN, 10);

    // Dark theme colors
    private static final Color BG_DARK = new Color(0x1c, 0x1a, 0x27);
    private static final Color PANEL_DARK = new Color(0x27, 0x24, 0x36);
    private static final Color BORDER_DARK = new Color(0x3a, 0x36, 0x4f);
    private static final Color TEXT_LIGHT = new Color(0xe4, 0xe2, 0xec);
    private static final Color ACCENT_BLUE = new Color(0x60, 0xa0, 0xff);
    private static final Color ACCENT_RED = new Color(0xff, 0x60, 0x80);
    private static final Color BUTTON_BG = new Color(0x30, 0x2d, 0x45);

    /**
     * Builds the main window and its panels, then asks for the player names.
     * The players and the game master are not created until the setup dialog is answered.
     */
    public GameGUI() {
        setTitle("Card Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BG_DARK);

        // no game yet, these are made after the setup dialog
        player1 = null;
        player2 = null;
        gameMaster = null;

        setupMainPanel();
        setupSidebarPanel();

        add(mainPanel, BorderLayout.CENTER);
        add(sidebarPanel, BorderLayout.EAST);

        createListeners();

        showSetupDialog();
    }

    /**
     * Sets up the two hand panels. The opponent's hand is on top and the player's hand is at the bottom.
     * Each hand has a token counter and 5 card slots.
     */
    private void setupMainPanel() {
        mainPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(BG_DARK);

        // Opponent hand panel (top)
        opponentPanel = new JPanel(new BorderLayout(5, 5));
        opponentPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_DARK), "OPPONENT HAND", 0, 0, BOLD_FONT, TEXT_LIGHT));
        opponentPanel.setBackground(PANEL_DARK);

        JPanel opponentHeader = new JPanel(new BorderLayout());
        opponentHeader.setBackground(PANEL_DARK);
        opponentTokenLabel = new JLabel("Tokens: 0");
        opponentTokenLabel.setFont(BOLD_FONT);
        opponentTokenLabel.setForeground(TEXT_LIGHT);
        opponentHeader.add(opponentTokenLabel, BorderLayout.EAST);
        opponentPanel.add(opponentHeader, BorderLayout.NORTH);

        // 5 card slots in one row
        opponentSlots = new JPanel(new GridLayout(1, 5, 5, 0));
        opponentSlots.setBackground(PANEL_DARK);
        for (int i = 0; i < 5; i++) {
            // every slot starts out empty
            opponentCardLabels[i] = new JLabel("EMPTY", SwingConstants.CENTER);
            opponentCardLabels[i].setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
            opponentCardLabels[i].setFont(MAIN_FONT);
            opponentCardLabels[i].setForeground(TEXT_LIGHT);
            opponentCardLabels[i].setBorder(BorderFactory.createLineBorder(BORDER_DARK));
            opponentCardLabels[i].setOpaque(true);
            opponentCardLabels[i].setBackground(PANEL_DARK);

            opponentSlots.add(opponentCardLabels[i]);
        }
        opponentPanel.add(opponentSlots, BorderLayout.CENTER);

        // Player hand panel (bottom)
        playerPanel = new JPanel(new BorderLayout(5, 5));
        playerPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_DARK), "YOUR HAND", 0, 0, BOLD_FONT, TEXT_LIGHT));
        playerPanel.setBackground(PANEL_DARK);

        JPanel playerHeader = new JPanel(new BorderLayout());
        playerHeader.setBackground(PANEL_DARK);
        playerTokenLabel = new JLabel("Tokens: 0");
        playerTokenLabel.setFont(BOLD_FONT);
        playerTokenLabel.setForeground(TEXT_LIGHT);
        playerHeader.add(playerTokenLabel, BorderLayout.EAST);
        playerPanel.add(playerHeader, BorderLayout.NORTH);

        // 5 card slots in one row
        playerSlots = new JPanel(new GridLayout(1, 5, 5, 0));
        playerSlots.setBackground(PANEL_DARK);
        for (int i = 0; i < 5; i++) {
            // every slot starts out empty
            playerCardLabels[i] = new JLabel("EMPTY", SwingConstants.CENTER);
            playerCardLabels[i].setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
            playerCardLabels[i].setFont(MAIN_FONT);
            playerCardLabels[i].setForeground(TEXT_LIGHT);
            playerCardLabels[i].setBorder(BorderFactory.createLineBorder(BORDER_DARK));
            playerCardLabels[i].setOpaque(true);
            playerCardLabels[i].setBackground(PANEL_DARK);

            playerSlots.add(playerCardLabels[i]);
        }
        playerPanel.add(playerSlots, BorderLayout.CENTER);

        mainPanel.add(opponentPanel);
        mainPanel.add(playerPanel);
    }

    /**
     * Sets up the sidebar on the right with the battle log and the buttons.
     */
    private void setupSidebarPanel() {
        sidebarPanel = new JPanel(new BorderLayout(5, 5));
        sidebarPanel.setPreferredSize(new Dimension(190, 600));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
        sidebarPanel.setBackground(BG_DARK);

        JLabel logTitle = new JLabel("BATTLE LOG");
        logTitle.setFont(TITLE_FONT);
        logTitle.setForeground(TEXT_LIGHT);
        sidebarPanel.add(logTitle, BorderLayout.NORTH);

        battleLog = new JTextArea();
        battleLog.setFont(LOG_FONT);
        battleLog.setEditable(false);
        battleLog.setLineWrap(true);
        battleLog.setWrapStyleWord(true);
        battleLog.setBackground(PANEL_DARK);
        battleLog.setForeground(TEXT_LIGHT);

        logScrollPane = new JScrollPane(battleLog);
        logScrollPane.setBorder(BorderFactory.createLineBorder(BORDER_DARK));
        logScrollPane.getViewport().setBackground(PANEL_DARK);
        sidebarPanel.add(logScrollPane, BorderLayout.CENTER);

        // buttons are stacked from top to bottom
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(BG_DARK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        attackButton = new JButton("ATTACK");
        attackButton.setFont(BOLD_FONT);
        attackButton.setForeground(TEXT_LIGHT);
        attackButton.setBackground(BUTTON_BG);
        attackButton.setBorder(BorderFactory.createLineBorder(BORDER_DARK));
        attackButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        attackButton.setMaximumSize(new Dimension(170, 32));
        buttonPanel.add(attackButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        swapButton = new JButton("SWAP");
        swapButton.setFont(BOLD_FONT);
        swapButton.setForeground(TEXT_LIGHT);
        swapButton.setBackground(BUTTON_BG);
        swapButton.setBorder(BorderFactory.createLineBorder(BORDER_DARK));
        swapButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        swapButton.setMaximumSize(new Dimension(170, 32));
        buttonPanel.add(swapButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JSeparator separator = new JSeparator();
        separator.setForeground(BORDER_DARK);
        buttonPanel.add(separator);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        newGameButton = new JButton("NEW GAME");
        newGameButton.setFont(BOLD_FONT);
        newGameButton.setForeground(TEXT_LIGHT);
        newGameButton.setBackground(BUTTON_BG);
        newGameButton.setBorder(BorderFactory.createLineBorder(BORDER_DARK));
        newGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        newGameButton.setMaximumSize(new Dimension(170, 32));
        buttonPanel.add(newGameButton);

        sidebarPanel.add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Adds one listener to the attack, swap, and new game buttons.
     */
    private void createListeners() {
        ActionListener listener = new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                // find out which button was clicked
                Object source = ae.getSource();
                if (source == attackButton) {
                    handleAttack();
                } 
                else if (source == swapButton) {
                    handleSwap();
                } 
                else if (source == newGameButton) {
                    handleNewGame();
                }
            }
        };

        attackButton.addActionListener(listener);
        swapButton.addActionListener(listener);
        newGameButton.addActionListener(listener);
    }

    
    /**
     * Runs when the attack button is clicked. Does nothing if there is no game yet or a winner already exists.
     */
    private void handleAttack() {
        if (gameMaster == null || gameMaster.hasWinner()) return;

        playSound("husshuss.wav");

        // let the game master handle the attack, then show what happened
        String result = gameMaster.play("attack");
        logMessage(result);

        // refresh everything the attack could have changed
        updatePlayerHandDisplay();
        updateTokenDisplay();
        updateActiveCardIndicators();
        checkGameEnd();
    }

    /**
     * Runs when the swap button is clicked. Does nothing if there is no game yet or a winner already exists.
     */
    private void handleSwap() {
        if (gameMaster == null || gameMaster.hasWinner()) return;

        String result = gameMaster.play("swap");
        logMessage(result);

        updatePlayerHandDisplay();
        updateActiveCardIndicators();
        checkGameEnd();
    }

    /**
     * Runs when the new game button is clicked. Clears the old game and opens the setup dialog again.
     */
    private void handleNewGame() {
        resetGame();
        showSetupDialog();
    }

    /**
     * Adds a message to the top of the battle log so the newest one is always first.
     * @param msg the message to add. Empty or null messages are ignored
     */
    private void logMessage(String msg) {
        if (msg == null || msg.isEmpty()) return;
        battleLog.insert(msg, 0);
        // scroll back to the top so the newest message is visible
        battleLog.setCaretPosition(0);
    }

    /**
     * Shows the setup dialog where the player names and the game options are chosen.
     * Starts the game if OK is clicked and closes the program if the dialog is cancelled.
     */
    private void showSetupDialog() {
        // the setup form is built here and shown inside a dialog
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBackground(PANEL_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel label1 = new JLabel("Player 1 Name:");
        label1.setForeground(TEXT_LIGHT);
        JTextField field1 = new JTextField("Player 1");
        field1.setBackground(BUTTON_BG);
        field1.setForeground(TEXT_LIGHT);
        field1.setBorder(BorderFactory.createLineBorder(BORDER_DARK));

        JLabel label2 = new JLabel("Player 2 Name:");
        label2.setForeground(TEXT_LIGHT);
        JTextField field2 = new JTextField("Player 2");
        field2.setBackground(BUTTON_BG);
        field2.setForeground(TEXT_LIGHT);
        field2.setBorder(BorderFactory.createLineBorder(BORDER_DARK));

        JCheckBox randomCheck = new JCheckBox("Enable random deal");
        randomCheck.setBackground(PANEL_DARK);
        randomCheck.setForeground(TEXT_LIGHT);
        randomCheck.setSelected(isRandomDeal);

        JCheckBox fileCheck = new JCheckBox("Load deck from file");
        fileCheck.setBackground(PANEL_DARK);
        fileCheck.setForeground(TEXT_LIGHT);
        fileCheck.setSelected(useFileDeck);

        panel.add(label1);
        panel.add(field1);
        panel.add(label2);
        panel.add(field2);
        panel.add(randomCheck);
        panel.add(new JLabel(""));
        panel.add(fileCheck);
        panel.add(new JLabel(""));

        int result = JOptionPane.showConfirmDialog(
            this, panel, "New Game - Setup",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name1 = field1.getText().trim();
            String name2 = field2.getText().trim();
            isRandomDeal = randomCheck.isSelected();
            useFileDeck = fileCheck.isSelected();

            // use the default names if the fields were left blank
            if (name1.isEmpty()) name1 = "Player 1";
            if (name2.isEmpty()) name2 = "Player 2";

            startGame(name1, name2);
        } else {
            // cancelled, so close the program
            System.exit(0);
        }
    }

    /**
     * Creates the players and the game master, then deals the cards one by one using a timer.
     * The buttons are enabled once both hands are full.
     * @param name1 the name of player 1
     * @param name2 the name of player 2
     */
    private void startGame(String name1, String name2) {
        setControlButtonsEnabled(false);
        player1 = new Player(name1);
        player2 = new Player(name2);
        gameMaster = new GameMaster(player1, player2, isRandomDeal, useFileDeck);

        battleLog.setText("");
        updateTokenDisplay();
        updateActiveCardIndicators();

        // This deals one card every 300 ms so the cards show up one by one. I wanted to simulate the game master "handing out" the cards. 
        Timer dealTimer = new Timer(300, null);
        dealTimer.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // stop dealing once both hands are full, then the game can start
                if (player1.handIsFull() && player2.handIsFull()) {
                    dealTimer.stop();
                    logMessage("\n>>> GAME STARTED - " + player1.getName() + "'s TURN <<<\n");
                    setControlButtonsEnabled(true);
                    return;
                }
                String result = gameMaster.dealCard();
                logMessage(result);
                updatePlayerHandDisplay();
                updateTokenDisplay();
            }
        });
        dealTimer.start();
    }

    /**
     * Removes the current game and puts the screen back to its empty state.
     */
    private void resetGame() {
        player1 = null;
        player2 = null;
        gameMaster = null;
        battleLog.setText("");
        clearCardSlots();
        updateTokenDisplay();
        updateActiveCardIndicators();
        setControlButtonsEnabled(false);
    }

    /**
     * Removes the cards from all the slots. The first slot says ACTIVE and the rest say EMPTY.
     */
    private void clearCardSlots() {
        for (int i = 0; i < 5; i++) {
            opponentCardLabels[i].setIcon(null);
            opponentCardLabels[i].setText(i == 0 ? "ACTIVE" : "EMPTY");
            opponentCardLabels[i].setBorder(BorderFactory.createLineBorder(BORDER_DARK));

            playerCardLabels[i].setIcon(null);
            playerCardLabels[i].setText(i == 0 ? "ACTIVE" : "EMPTY");
            playerCardLabels[i].setBorder(BorderFactory.createLineBorder(BORDER_DARK));
        }
    }

    /**
     * Turns the attack and swap buttons on or off.
     * @param enabled true to turn the buttons on, false to turn them off
     */
    private void setControlButtonsEnabled(boolean enabled) {
        attackButton.setEnabled(enabled);
        swapButton.setEnabled(enabled);
    }

    /**
     * Updates the card slots of both players to match their current cards.
     * Uses the card image if there is one, otherwise it shows the card name.
     */
    private void updatePlayerHandDisplay() {
        if (player1 == null || player2 == null) return;

        // player 1 is the bottom hand and player 2 is the top hand
        Card[] p1Cards = player1.getCards();
        Card[] p2Cards = player2.getCards();

        for (int i = 0; i < 5; i++) {
            Card card = p1Cards[i];
            if (card != null) {
                // try the card image first, use the card name if there is none
                ImageIcon icon = loadCardImage(card.getName().toLowerCase() + ".png");
                if (icon != null) {
                    playerCardLabels[i].setIcon(icon);
                    playerCardLabels[i].setText("");
                } else {
                    playerCardLabels[i].setIcon(null);
                    playerCardLabels[i].setText(card.getName());
                }
            } else {
                // no card in this slot
                playerCardLabels[i].setIcon(null);
                playerCardLabels[i].setText(i == 0 ? "ACTIVE" : "EMPTY");
            }
        }

        for (int i = 0; i < 5; i++) {
            Card card = p2Cards[i];
            if (card != null) {
                ImageIcon icon = loadCardImage(card.getName().toLowerCase() + ".png");
                if (icon != null) {
                    opponentCardLabels[i].setIcon(icon);
                    opponentCardLabels[i].setText("");
                } else {
                    opponentCardLabels[i].setIcon(null);
                    opponentCardLabels[i].setText(card.getName());
                }
            } else {
                // no card in this slot
                opponentCardLabels[i].setIcon(null);
                opponentCardLabels[i].setText(i == 0 ? "ACTIVE" : "EMPTY");
            }
        }
    }

    /**
     * Updates the token counters of both players.
     */
    private void updateTokenDisplay() {
        if (player1 != null) {
            playerTokenLabel.setText("Tokens: " + player1.getTokens());
        }
        if (player2 != null) {
            opponentTokenLabel.setText("Tokens: " + player2.getTokens());
        }
    }

    /**
     * Puts a thick border on each player's active card. Player 1 is blue and player 2 is red.
     */
    private void updateActiveCardIndicators() {
        if (player1 == null || player2 == null) return;

        // slot 0 is always the active card
        playerCardLabels[0].setBorder(BorderFactory.createLineBorder(ACCENT_BLUE, 3));
        opponentCardLabels[0].setBorder(BorderFactory.createLineBorder(ACCENT_RED, 3));
    }

    /**
     * Checks if there is a winner. If there is, it logs the report, disables the buttons and shows the game over dialog.
     */
    private void checkGameEnd() {
        if (gameMaster != null && gameMaster.hasWinner()) {
            String report = gameMaster.gameReport();
            logMessage(report);
            setControlButtonsEnabled(false);
            JOptionPane.showMessageDialog(this, report, "Game Over", JOptionPane.PLAIN_MESSAGE);
        }
    }

    /**
     * Loads a card image from the assets/cards folder and resizes it to fit a card slot.
     * @param filename the file name of the image, like "name.png"
     * @return the image, or null if the file does not exist
    */
    private ImageIcon loadCardImage(String filename) {
        File file = new File("assets/cards/" + filename);
        if (!file.exists()) {
            return null;
        }
        ImageIcon icon = new ImageIcon(file.getPath());
        Image scaled = icon.getImage().getScaledInstance(CARD_WIDTH, CARD_HEIGHT, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    /**
     * Plays a sound file once. Does nothing if the file does not exist.
     * @param filePath the path of the .wav file
     */
    private void playSound(String filePath) {
        try {
            File soundFile = new File(filePath);
            // no sound file means no sound, the game still works
            if (!soundFile.exists()) return;

            AudioInputStream audioInput = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInput);
            clip.start();
        } 
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Sets the size of the window, centers it on the screen and shows it.
     * @param w the width of the window
     * @param h the height of the window
     */
    public void setupGUI(int w, int h) {
        setSize(w, h);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}