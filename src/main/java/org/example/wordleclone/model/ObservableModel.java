package org.example.wordleclone.model;

import org.example.wordleclone.model.events.ModelListener;
import java.util.ArrayList;
import java.util.List;

/**
 * ObservableModel is an abstract base class that allows other parts of the program
 * to "observe" changes in the Model
 * This keeps the UI automatically updated whenever the game state changes
 */
public abstract class ObservableModel {

    /** List of objects (usually Views) that are observing this model */
    private final List<ModelListener> listeners = new ArrayList<>();

    public void addListener(ModelListener l) {
        listeners.add(l);
    }

    public void removeListener(ModelListener l) {
        listeners.remove(l);
    }

    protected void notifyChanged() {
        listeners.forEach(ModelListener::onModelChanged);
    }
}
