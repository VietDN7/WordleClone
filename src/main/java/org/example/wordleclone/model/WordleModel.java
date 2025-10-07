package org.example.wordleclone.model;

import java.util.ArrayList;
import java.util.List;

/**
 * WordleModel is the main logic class for the Wordle game
 * It represents the "Model" part of the MVC architecture
 * It contains:
 *  - The game rules (how guesses are evaluated)
 *  - The game data (current GameState)
 *  - Communication with the dictionary (valid words and random secret)
 */
public class WordleModel extends ObservableModel {

    /** Provides the list of valid words and random word generation */
    private final WordDictionary dictionary;

    /** Holds the current state of the game: secret, history, finished flag, etc. */
    private GameState state;

    public WordleModel(WordDictionary dictionary, String initialSecret, int maxTries) {
        this.dictionary = dictionary;
        this.state = new GameState(
                // If no secret is provided, choose one randomly
                initialSecret != null ? initialSecret.toUpperCase() : dictionary.randomSecret(),
                maxTries
        );
    }

    public GameState getState() {
        return state;
    }

    /**
     * Evaluates a player's guess and produces feedback for each letter
     * Also updates the game state and notifies listeners
     */
    public GuessFeedback evaluateGuess(String guessRaw) {
        // If the game is already finished, don’t allow new guesses
        if (state.isFinished())
            throw new IllegalStateException("Game is over");

        // Clean and normalize the guess
        String guess = guessRaw.trim().toUpperCase();

        // Validate length
        if (guess.length() != 5)
            throw new IllegalArgumentException("Guess must be 5 letters");

        // Validate that it's a real word
        if (!dictionary.isValidWord(guess))
            throw new IllegalArgumentException("Not in dictionary");

        String secret = state.secret();
        var hints = new ArrayList<LetterHint>(5);

        // Letter counts for the secret (used to handle duplicate letters)
        int[] counts = new int[26];
        for (char c : secret.toCharArray())
            counts[c - 'A']++;

        // Pass 1: Check CORRECT letters
        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == secret.charAt(i)) {
                hints.add(LetterHint.CORRECT);      // Exact match (green)
                counts[guess.charAt(i) - 'A']--;    // Consume that letter
            } else {
                hints.add(null);    // Placeholder for now
            }
        }

        // Pass 2: Check PRESENT or ABSENT
        for (int i = 0; i < 5; i++) {
            if (hints.get(i) == null) {     // Only fill the unmatched ones
                int idx = guess.charAt(i) - 'A';
                if (counts[idx] > 0) {
                    hints.set(i, LetterHint.PRESENT);   // Letter exists but in wrong place (yellow)
                    counts[idx]--;
                } else {
                    hints.set(i, LetterHint.ABSENT);    // Letter not in word at all (gray)
                }
            }
        }

        // Create feedback record for this guess
        GuessFeedback fb = new GuessFeedback(guess, List.copyOf(hints));

        // Add feedback to the game state (which tracks history and win/loss)
        state.addFeedback(fb);

        // Notify any listeners (like the View) that the model changed
        notifyChanged();

        return fb;
    }

    /**
     * Starts a new game, either with a provided secret word or a random one
     * Keeps the same max number of tries as the previous game
     */
    public void newGame(String secretOrNull) {
        // Reset the game state with a new secret word
        this.state = new GameState(
                secretOrNull != null ? secretOrNull.toUpperCase() : dictionary.randomSecret(),
                state.maxTries()
        );

        // Notify the View to reset the UI
        notifyChanged();
    }
}
