# Wordle Clone

## Team Member
- Viet 016509194

## Demo Video
- https://drive.google.com/file/d/1pKFM_TYbKgAcmsDRomR86wPZHX9MXdnF/view?usp=sharing

## How to Run
1. **Clone the repository**
2. **Open in IntelliJ IDEA**  
   Make sure your **Project SDK** is set to **Java 21** or higher.
3. **Run configuration (JavaFX requirement):**
4. **Run the app:**  
   Right-click `MainApp.java` -> **Run 'MainApp.main()'**

---

## Features Implemented
- **Core Wordle Gameplay:**  
  Players have up to 6 attempts to guess a 5-letter secret word.
- **Feedback System:**
    - **Green:** Correct letter, correct position
    - **Yellow:** Correct letter, wrong position
    - **Gray:** Letter not in the word
- **Dictionary Validation:**  
  Only valid English words from the provided `wordle-answers-alphabetical.txt` are accepted.
- **On-Screen & Physical Keyboard:**  
  Supports both clickable letter buttons and physical keyboard input.
- **MVC Architecture:**  
  Separates Model (logic), View (UI), and Controller (input).
- **Observer Pattern:**  
  View automatically updates when Model changes.
- **New Game Option:**  
  Quickly start a new round with a fresh random secret word.

---

## Controls
- **Keyboard (physical):**
    - Type letters (A–Z) -> input guess
    - **Enter** -> submit guess
    - **Backspace** -> delete a letter
- **On-screen keyboard:**
    - Click letters to type
    - Click **Enter** or **Backspace** to submit/delete
- **Button:**
    - **New Game** -> starts a fresh round

---

## Known Issues
- Word list is limited to provided `wordle-answers-alphabetical.txt` words.
- UI layout may slightly vary depending on screen resolution.

---

## External Libraries
- **JavaFX 21.0.6** - User interface framework
- **JUnit 5.12.1** - Unit testing framework
