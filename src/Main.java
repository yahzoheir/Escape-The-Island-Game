import controller.GameSetupController;
import view.MainView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainView mainView = new MainView();
            // Initialize the game setup controller
            //mainView.reinitializeGameSetupController();
        });
    }
}