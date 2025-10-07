package org.example.wordleclone.model;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

/**
 * ResourceWordDictionary loads and manages a list of valid Wordle words
 * from a text file bundled inside the project’s resources folder
 */
public class ResourceWordDictionary implements WordDictionary {

    /** A list containing all words from the dictionary file */
    private final List<String> words;

    /** A set containing all valid words (for fast lookup and validation) */
    private final Set<String> valid;

    /** Random generator used to pick a random secret word */
    private final Random random = new Random();

    public ResourceWordDictionary(String resourcePath) {
        try (
                // Open the resource file as an input stream
                var in = getClass().getResourceAsStream(resourcePath);

                // Wrap the stream in a BufferedReader
                var br = new BufferedReader(new InputStreamReader(in))
        ) {
            // Read all lines, clean them up, and collect only valid 5-letter words
            words = br.lines()
                    .map(String::trim)          // Remove spaces or line breaks
                    .map(String::toUpperCase)   // Standardize to uppercase for consistency
                    .filter(s -> s.length() == 5)   // Keep only 5-letter words
                    .toList();

            // Create a HashSet for fast validation checks (O(1) lookup)
            valid = new HashSet<>(words);

        } catch (Exception e) {
            // If the file can’t be read, throw a runtime exception with a clear message
            throw new RuntimeException("Failed to load dictionary: " + resourcePath, e);
        }
    }

    /** Checks whether a given word is valid */
    @Override
    public boolean isValidWord(String word) {
        return valid.contains(word.toUpperCase());
    }

    /** Picks a random secret word from the dictionary list */
    @Override
    public String randomSecret() {
        return words.get(random.nextInt(words.size()));
    }

    /**
     * Returns an unmodifiable view of all valid words
     * This prevents external code from modifying the dictionary
     */
    @Override
    public Set<String> allWords() {
        return Collections.unmodifiableSet(valid);
    }
}
