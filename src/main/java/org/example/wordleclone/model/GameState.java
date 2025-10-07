package org.example.wordleclone.model;

import java.util.ArrayList;
import java.util.List;

/**
 * GameState represents the current state of a Wordle game
 * It stores:
 *  - The secret word the player is trying to guess
 *  - The maximum number of allowed guesses
 *  - The history of all guesses made so far
 *  - Whether the game has finished
 */
public class GameState {
    /** The secret 5-letter word to be guessed (always stored in uppercase) */
    private final String secret;

    /** The maximum number of attempts allowed in this game */
    private final int maxTries;

    /** A list of all previous guesses, each with its feedback colors */
    private final List<GuessFeedback> history = new ArrayList<>();

    /** Indicates whether the game has ended */
    private boolean finished;

    public GameState(String secret, int maxTries) {
        this.secret = secret.toUpperCase(); // Standardize to uppercase for comparisons
        this.maxTries = maxTries;
    }

    public String secret() {
        return secret;
    }

    public int maxTries() {
        return maxTries;
    }

    /**
     * Returns an unmodifiable copy of the guess history
     * This prevents external modification to internal state
     */
    public List<GuessFeedback> history() { return List.copyOf(history); }

    public boolean isFinished() {
        return finished;
    }

    /** Adds a new GuessFeedback to the history and updates the finished flag */
    void addFeedback(GuessFeedback fb) {
        history.add(fb);
        finished = fb.isWin() || history.size() >= maxTries;
    }
}
