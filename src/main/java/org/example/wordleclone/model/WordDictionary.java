package org.example.wordleclone.model;

import java.util.Set;

/**
 * The WordDictionary interface defines the contract for any class
 * that provides a list of valid Wordle words and can generate random secret words
 * It abstracts away *how* the words are obtained, allowing different implementations:
 *  - ResourceWordDictionary → loads words from a text file in resources
 *  - (Another idea) OnlineWordDictionary -> could fetch words from a web API
 */
public interface WordDictionary {

    /**
     * Checks if the given word exists in the dictionary
     * Used to validate user guesses before evaluating them
     */
    boolean isValidWord(String word);

    /**
     * Returns a random valid word from the dictionary
     * This is used as the secret word for a new game
     */
    String randomSecret();

    /**
     * Returns all valid words in the dictionary
     * Useful for testing, debugging, or showing word lists
     */
    Set<String> allWords();
}
