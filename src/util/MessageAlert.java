package util;

import javafx.scene.control.Alert;

/** Displays application error and confirmation dialogs. */
public class MessageAlert {
    /**
     * Shows an error dialog.
     *
     * @param owner the owner window, or {@code null}
     * @param message the error message
     */
    public static void showError(javafx.stage.Stage owner, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows an informational dialog.
     *
     * @param owner the owner window, or {@code null}
     * @param title the dialog title
     * @param message the informational message
     */
    public static void showMessage(javafx.stage.Stage owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        if (owner != null) alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
