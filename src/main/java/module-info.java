module org.example.wordleclone {
    requires javafx.controls;
    requires javafx.fxml;

    exports org.example.wordleclone;
    exports org.example.wordleclone.model;
    exports org.example.wordleclone.control;
    exports org.example.wordleclone.view;
    exports org.example.wordleclone.model.events;

    opens org.example.wordleclone.view to javafx.fxml;
}
