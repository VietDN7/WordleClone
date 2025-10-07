package org.example.wordleclone.control;

import org.example.wordleclone.model.WordDictionary;
import org.example.wordleclone.model.WordleModel;

public class GameController {

    // The main game logic (model)
    private final WordleModel model;

    // Dictionary that validates words and provides random secret words
    private final WordDictionary dictionary;

    // Tracks the current guess the user is typing
    private final StringBuilder current = new StringBuilder();

    public GameController(WordleModel model, WordDictionary dictionary) {
        this.model = model;
        this.dictionary = dictionary;
    }

    public WordleModel getModel() {
        return model;
    }

    /**
     * Called when the user types or clicks a letter
     * Adds a letter to the current guess if it’s valid and not too long
     */
    public void onLetter(char ch) {
        if (current.length() < 5 && Character.isLetter(ch)) {
            current.append(Character.toUpperCase(ch));  // Store as uppercase
        }
    }

    /**
     * Called when the user presses Backspace
     * Removes the last letter from the current guess
     */
    public void onBackspace() {
        if (!current.isEmpty()) {
            current.deleteCharAt(current.length() - 1);
        }
    }

    /**
     * Called when the user presses Enter
     * Submits the current 5-letter guess to the model for evaluation,
     * then clears the input buffer
     */
    public void onEnter() {
        if (current.length() == 5) {    // Only allow full 5-letter guesses
            try {
                model.evaluateGuess(current.toString());    // Check against the secret word
            } catch (IllegalArgumentException ex) {
                // Word is invalid
            }
            current.setLength(0);   // Clear current guess
        }
    }

    public String getCurrentBuffer() {
        return current.toString();
    }

    /** Starts a new game with a new random secret word */
    public void onNewGame() {
        model.newGame(null);
    }
}
