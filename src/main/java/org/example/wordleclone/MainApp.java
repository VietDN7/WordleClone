package org.example.wordleclone;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.example.wordleclone.control.GameController;
import org.example.wordleclone.model.ResourceWordDictionary;
import org.example.wordleclone.model.WordDictionary;
import org.example.wordleclone.model.WordleModel;
import org.example.wordleclone.view.GameView;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // 1) Load the FXML layout (View structure)
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/game-view.fxml"));
        Parent root = loader.load();

        // 2) Get the GameView controller created by the FXML loader
        GameView view = loader.getController();

        // 3) Create the Model (game logic) and Dictionary
        WordDictionary dict = new ResourceWordDictionary("/wordle-answers-alphabetical.txt");
        WordleModel model = new WordleModel(dict, null, 6); // Null -> random secret, 6 tries

        // 4) Create the Controller
        GameController controller = new GameController(model, dict);

        // 5) Initialize the View with the Controller
        view.init(controller);

        // 6) Enable physical keyboard input
        view.attachKeyHandlers(root);

        // 7) Configure and show the window
        stage.setTitle("Wordle Clone");
        stage.setScene(new Scene(root, 480, 640));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    @SuppressWarnings("unused")
    public static void main(String[] args) {
        launch(args);
    }
}
