package org.example.wordleclone.view;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

import org.example.wordleclone.control.GameController;
import org.example.wordleclone.model.GameState;
import org.example.wordleclone.model.GuessFeedback;
import org.example.wordleclone.model.LetterHint;
import org.example.wordleclone.model.events.ModelListener;

/**
 * GameView is the "View" component in the MVC architecture
 * It handles:
 *  - Displaying the game grid (guesses and feedback colors)
 *  - Showing the on-screen keyboard
 *  - Responding to user input (via buttons or the physical keyboard)
 *  - Updating automatically when the Model changes (observer pattern)
 */
public class GameView implements ModelListener {
    // References to UI elements from the FXML file
    @FXML private GridPane grid;        // The 6x5 Wordle grid
    @FXML private GridPane keyboard;    // The on-screen keyboard
    @FXML private Label statusLabel;    // Displays turn info or win/loss messages

    // Controller reference (connects View to Model)
    private GameController controller;

    /**
     * Called once when the view is first created
     * Sets up the controller, registers for model updates, and builds the keyboard
     */
    public void init(GameController controller) {
        this.controller = controller;
        controller.getModel().addListener(this);    // Observe model changes
        buildKeyboard();    // Create on-screen keyboard buttons
        redraw();           // Draw initial screen
    }

    @FXML
    private void initialize() {
        // Called automatically when the FXML is loaded
    }

    // Tile rendering helpers
    /** Creates a colored tile for a letter with a given feedback hint */
    private Region tile(String letter, LetterHint hint) {
        Label l = new Label(letter);
        l.setMinSize(48, 48);
        l.setMaxSize(48, 48);

        String color = switch (hint) {
            case CORRECT -> "#6aaa64";  // Green
            case PRESENT -> "#c9b458";  // Yellow
            case ABSENT  -> "#787c7e";  // Gray
        };

        l.setStyle("""
            -fx-background-color: %s;
            -fx-alignment: center;
            -fx-text-fill: white;
            -fx-font-size: 18;
            -fx-font-weight: bold;
            -fx-background-radius: 6;
        """.formatted(color));
        return l;
    }

    /** Creates a neutral "pending" tile used while the player is typing a guess */
    private Region pendingTile(String letter) {
        Label l = new Label(letter);
        l.setMinSize(48, 48);
        l.setMaxSize(48, 48);
        l.setStyle("""
            -fx-background-color: #eeeeee;
            -fx-border-color: #bbbbbb;
            -fx-border-width: 2;
            -fx-background-radius: 6;
            -fx-alignment: center;
            -fx-font-size: 18;
            -fx-font-weight: bold;
        """);
        return l;
    }

    // Redraw logic
    /** Rebuilds the grid based on the current game state */
    public void redraw() {
        grid.getChildren().clear();
        GameState s = controller.getModel().getState();

        // Past guesses
        int row = 0;
        for (GuessFeedback fb : s.history()) {
            for (int col = 0; col < 5; col++) {
                String ch = String.valueOf(fb.guess().charAt(col));
                grid.add(tile(ch, fb.hints().get(col)), col, row);
            }
            row++;
        }

        // Current guess
        if (!s.isFinished()) {
            String buf = controller.getCurrentBuffer();
            for (int col = 0; col < 5; col++) {
                String ch = (col < buf.length()) ? String.valueOf(buf.charAt(col)) : "";
                grid.add(pendingTile(ch), col, row);
            }
        }

        statusLabel.setText(s.isFinished()
                ? (s.history().getLast().isWin()
                ? "You Win!"
                : "Out of tries. Secret: " + s.secret())
                : "Turn " + (s.history().size() + 1) + " / " + s.maxTries());
    }

    //Keyboard setup
    /** Builds the on-screen keyboard */
    private void buildKeyboard() {
        String[] rows = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};
        keyboard.getChildren().clear();

        for (int r = 0; r < rows.length; r++) {
            char[] letters = rows[r].toCharArray();
            for (int c = 0; c < letters.length; c++) {
                char ch = letters[c];
                Button b = new Button(String.valueOf(ch));
                b.setMinSize(34, 48);

                // Don’t steal keyboard focus
                b.setFocusTraversable(false);

                // Click handler - type the letter
                b.setOnAction(e -> {
                    controller.onLetter(ch);
                    redraw();
                    e.consume();
                });

                keyboard.add(b, c, r);
            }
        }

        // Enter and Backspace buttons
        Button enter = new Button("Enter");
        enter.setMinSize(72, 48);
        enter.setFocusTraversable(false);
        enter.setOnAction(e -> {
            controller.onEnter();
            redraw();
            e.consume();
        });

        Button back = new Button("Backspace");
        back.setMinSize(72, 48);
        back.setFocusTraversable(false);
        back.setOnAction(e -> {
            controller.onBackspace();
            redraw();
            e.consume();
        });

        keyboard.add(enter, 0, 3, 3, 1);
        keyboard.add(back, 8, 3, 2, 1);
    }

    //Physical keyboard
    /** Allows typing with the physical keyboard */
    public void attachKeyHandlers(Parent root) {
        root.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode().isLetterKey()) {
                controller.onLetter(e.getText().toUpperCase().charAt(0));
                redraw();
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER) {
                controller.onEnter();
                redraw();
                e.consume();
            } else if (e.getCode() == KeyCode.BACK_SPACE) {
                controller.onBackspace();
                redraw();
                e.consume();
            }
        });
    }

    //FXML button actions
    /** Called when the "New Game" button is clicked */
    @FXML public void onNewGame() { controller.onNewGame(); redraw(); }

    //Model observer callback
    /** Called when the model changes (Observer pattern) */
    @Override
    public void onModelChanged() {
        redraw();
    }
}
