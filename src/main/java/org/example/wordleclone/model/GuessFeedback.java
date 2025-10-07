package org.example.wordleclone.model;

import java.util.List;

/**
 * GuessFeedback represents the result of a single guess in the Wordle game
 * It stores:
 *  - The player's guessed word
 *  - A list of LetterHint values for each letter position
 */
public record GuessFeedback(String guess, List<LetterHint> hints) {
    public boolean isWin() {
        return hints.stream().allMatch(h -> h == LetterHint.CORRECT);
    }
}
