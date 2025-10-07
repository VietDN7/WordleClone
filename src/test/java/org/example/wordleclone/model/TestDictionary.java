package org.example.wordleclone.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Small, deterministic dictionary for unit tests */
class TestDictionary implements WordDictionary {
    private final Set<String> words = new HashSet<>();
    private final String random;

    TestDictionary(String randomSecret, String... words) {
        for (String w : words) this.words.add(w.toUpperCase());
        this.random = randomSecret.toUpperCase();
        this.words.add(this.random);
    }

    @Override public boolean isValidWord(String word) {
        return words.contains(word.toUpperCase());
    }

    @Override public String randomSecret() { return random; }

    @Override public Set<String> allWords() { return Collections.unmodifiableSet(words); }
}
