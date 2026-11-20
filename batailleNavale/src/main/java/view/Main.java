package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Parameter;

public class Main {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }

    public static class App extends Application {
        @Override
        public void start(Stage stage) {
            stage.setTitle(Parameter.getText("title"));
            stage.setScene(new Scene(new GameInterfaceGame()));
            stage.show();
        }
    }
}
