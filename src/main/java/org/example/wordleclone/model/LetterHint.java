package org.example.wordleclone.model;

public enum LetterHint {
    CORRECT,    // Letter is correct and in the correct position (green)
    PRESENT,    // Letter exists in the word but wrong position (yellow)
    ABSENT      // Letter does not appear in the secret word (gray)
}
