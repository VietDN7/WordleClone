# Project Report

## Design Decisions

### Architecture
This project follows a clean **Model–View–Controller (MVC)** architecture to separate concerns between data, logic, and user interface.

- **Model:**  
  The `model` package contains all game logic and state.
    - `WordleModel` manages guesses, feedback, and win/loss detection.
    - `GameState` stores the secret word, history, and progress.
    - `WordDictionary` (interface) defines how valid words are checked, and `ResourceWordDictionary` implements it using a `.txt` file.
    - `ObservableModel` and `ModelListener` implement an **Observer pattern**, allowing the View to automatically update when the Model changes.

- **View:**  
  The `view` package handles all JavaFX UI components.
    - `GameView` controls the grid, keyboard, and status label.
    - It listens to model updates and redraws the interface accordingly.

- **Controller:**  
  The `control` package translates user actions (keyboard, mouse clicks) into model operations.
    - `GameController` handles typing, submitting guesses, deleting letters, and starting new games.

- **Why JavaFX:**  
  JavaFX was chosen for its declarative FXML structure and built-in styling via CSS-like syntax. I also have more experience with JavaFX.

---

### Data Structures

- **Game State Representation:**  
  The game state is modeled using **objects**:
    - `GameState` holds the secret word (`String`), max tries (`int`), and a list of previous guesses (`List<GuessFeedback>`).
    - Each `GuessFeedback` contains a guess (`String`) and a list of `LetterHint` enums representing each letter’s feedback color.

- **Feedback System:**  
  Feedback colors are implemented with the `LetterHint` enum (`CORRECT`, `PRESENT`, `ABSENT`), allowing clear, type-safe logic and easy color mapping in the UI.

- **Dictionary:**  
  The `WordDictionary` interface defines how words are validated.  
  The implementation uses a **List** for random word selection and a **HashSet** for O(1) validity checks.

**Reasoning:**  
Objects and collections were used instead of arrays to increase flexibility and readability.

---

### Algorithms

**1. Guess Evaluation (Core Algorithm):**  
The algorithm compares the player's guess with the secret word in two passes:
- **Pass 1:** Marks letters that are exactly correct (green).
- **Pass 2:** For remaining letters, marks “present” (yellow) if still available in the secret word or “absent” (gray) otherwise.

This ensures duplicate letters are handled correctly (e.g., “APPLE” vs “ALLEY”).

**Complexity:**  
Each guess is evaluated in **O(n)** time, where *n = 5* (the word length).  
Since *n* is constant, the algorithm runs in effectively **O(1)** per guess.

**2. Dictionary Validation:**  
Uses a **HashSet** for word lookups, giving O(1) average-case complexity for validation.

**3. Random Word Selection:**  
A simple `Random.nextInt()` call chooses a word from the list in **O(1)** time.

---

## Challenges Faced

1. **Challenge:** Handling duplicate letters correctly in feedback.  
   **Solution:**  
   Implemented a two-pass algorithm. First, identify exact matches and decrement letter counts, then mark remaining letters as “present” only if still available. This fixed issues with words like “APPLE” and “ALLEY”.

2. **Challenge:** Centering and aligning UI components in JavaFX.  
   **Solution:**  
   Used `StackPane` and `VBox` layouts with explicit alignment attributes (`alignment="CENTER"`) to keep the grid and keyboard centered consistently across window sizes.

3. **Challenge:** Mixing on-screen and physical keyboard input.  
   **Solution:**  
   Registered both `Button` actions and `KeyEvent` filters in `GameView`, ensuring input consistency and preventing duplicate events.

---

## What I Learned

- **OOP Principles Reinforced:**
    - **Encapsulation:** Each class manages its own state and logic.
    - **Abstraction:** The dictionary interface hides data loading details.
    - **Polymorphism:** Model and dictionary implementations can be swapped easily.
    - **Inheritance:** `WordleModel` extends `ObservableModel` to inherit observer functionality.

- **Design Patterns:**
    - **MVC:** Enforced clean separation between data, logic, and UI.
    - **Observer Pattern:** View automatically reacts to model updates without tight coupling.

- **Testing Insights:**
    - Created over 8 JUnit tests to validate model logic.
    - Tests revealed boundary cases like duplicate letters and max tries handling.
    - Learned the value of mocking dependencies (e.g., using a `TestDictionary` for predictable test data).

---

## If I Had More Time

- **Feature Additions:**
    - Add keyboard color updates (gray/yellow/green) to reflect used letters.
    - Include statistics (win streaks, average tries, etc.).

- **Refactoring:**
    - Use JavaFX property bindings instead of manual redraw calls for real-time UI updates.

- **Performance Improvements:**
    - Cache frequently used dictionary data.
    - Allow loading of larger word lists without performance degradation.
