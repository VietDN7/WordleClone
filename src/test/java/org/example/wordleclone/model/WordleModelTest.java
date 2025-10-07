package org.example.wordleclone.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the core Wordle model logic */
class WordleModelTest {

    private WordleModel model;
    private TestDictionary dict;

    @BeforeEach
    void setUp() {
        // Build a tiny dictionary that contains all words we’ll use in tests
        // The "random secret" will be HELLO unless overridden by constructor in a test
        dict = new TestDictionary(
                "HELLO",
                "HELLO", "WORLD", "ALLEY", "BALLO", "CHESS", "CHEER", "EERIE",
                "APPLE", "ALERT", "ANGLE", "ABACK", "PARRY", "PARTY", "PROOF",
                "BRICK", "STICK", "REACT", "CHOSE", "HAPPY", "JUMPY",
                "ABCDE", "XXXXX", "OTHER"
        );
        model = new WordleModel(dict, "HELLO", 6);
    }

    @Test
    void correctGuessWinsImmediately() {
        GuessFeedback fb = model.evaluateGuess("HELLO");
        assertTrue(fb.isWin(), "All letters should be CORRECT");
        assertTrue(model.getState().isFinished(), "Game should be finished after a correct guess");
        assertEquals(1, model.getState().history().size(), "History should contain one guess");
        assertEquals("HELLO", model.getState().history().get(0).guess());
        assertEquals(List.of(
                LetterHint.CORRECT, LetterHint.CORRECT, LetterHint.CORRECT,
                LetterHint.CORRECT, LetterHint.CORRECT
        ), model.getState().history().get(0).hints());
    }

    @Test
    void invalidLengthThrows() {
        assertThrows(IllegalArgumentException.class, () -> model.evaluateGuess("HEY"), "Guess must be 5 letters");
        assertThrows(IllegalArgumentException.class, () -> model.evaluateGuess("TOOLONG"));
    }

    @Test
    void invalidDictionaryWordThrows() {
        // "ZZZZZ" is not in our test dictionary
        assertThrows(IllegalArgumentException.class, () -> model.evaluateGuess("ZZZZZ"));
    }

    @Test
    void dictionaryIsCaseInsensitive() {
        assertDoesNotThrow(() -> model.evaluateGuess("hello"), "Lowercase valid word should be accepted");
    }

    @Test
    void presentVsCorrectWithDuplicates() {
        // secret = BALLO  (B A L L O)
        model = new WordleModel(dict, "BALLO", 6);
        GuessFeedback fb = model.evaluateGuess("ALLEY"); // A L L E Y
        // Expected: [PRESENT, PRESENT, CORRECT, ABSENT, ABSENT]
        assertEquals(
                List.of(LetterHint.PRESENT, LetterHint.PRESENT, LetterHint.CORRECT, LetterHint.ABSENT, LetterHint.ABSENT),
                fb.hints(),
                "Duplicate handling should not overcount letters"
        );
    }

    @Test
    void absentWhenCountsExhausted() {
        // secret = CHEER (C H E E R) — two E's
        model = new WordleModel(dict, "CHEER", 6);
        GuessFeedback fb = model.evaluateGuess("EERIE"); // E E R I E
        // Expected: E,PRESENT; E,PRESENT; R,PRESENT; I,ABSENT; E,ABSENT (because two E's already consumed)
        assertEquals(
                List.of(LetterHint.PRESENT, LetterHint.PRESENT, LetterHint.PRESENT, LetterHint.ABSENT, LetterHint.ABSENT),
                fb.hints()
        );
    }

    @Test
    void gameEndsAfterMaxTriesAndBlocksFurtherGuesses() {
        // Small game with maxTries=2; both guesses valid but incorrect
        model = new WordleModel(dict, "WORLD", 2);
        model.evaluateGuess("HELLO");
        model.evaluateGuess("APPLE");
        assertTrue(model.getState().isFinished(), "Should be finished after reaching maxTries");
        assertThrows(IllegalStateException.class, () -> model.evaluateGuess("ALLEY"), "Cannot guess after game ends");
    }

    @Test
    void newGameResetsHistoryAndKeepsMaxTries() {
        model.evaluateGuess("APPLE");
        model.evaluateGuess("ALERT");
        assertEquals(2, model.getState().history().size());

        model.newGame("ABCDE"); // Give explicit secret from the dictionary
        assertFalse(model.getState().isFinished(), "New game should not be finished");
        assertEquals(0, model.getState().history().size(), "History must reset on newGame()");
        assertEquals(6, model.getState().maxTries(), "Max tries should persist across games");
        assertEquals("ABCDE", model.getState().secret());
    }

    @Test
    void historyIsUnmodifiableFromOutside() {
        var h = model.getState().history();
        assertThrows(UnsupportedOperationException.class, () -> h.add(
                new GuessFeedback("XXXXX", List.of(
                        LetterHint.ABSENT, LetterHint.ABSENT, LetterHint.ABSENT, LetterHint.ABSENT, LetterHint.ABSENT
                ))
        ), "history() should return an unmodifiable copy");
    }

    @Test
    void guessTrimmingAndUppercasing() {
        // Leading/trailing spaces and mixed case are accepted & normalized
        GuessFeedback fb = model.evaluateGuess("  hElLo  ");
        assertTrue(fb.isWin());
        assertEquals("HELLO", fb.guess());
    }
}
