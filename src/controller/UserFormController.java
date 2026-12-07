package controller;

import domain.Utilizator;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UtilizatorService;
import util.MessageAlert;

import exceptions.RepositoryException;
import exceptions.ServiceException;
import exceptions.ValidationException;

/** Controller for adding or editing one user. */
public class UserFormController {
    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;

    private UtilizatorService service;
    private Utilizator user;
    private boolean saved;

    /**
     * Configures the form for creating or editing a user.
     *
     * @param service the user service used to persist changes
     * @param user the user to edit, or {@code null} to create a new user
     */
    public void setService(UtilizatorService service, Utilizator user) {
        this.service = service;
        this.user = user;
        if (user != null) {
            lastNameField.setText(user.getNume());
            firstNameField.setText(user.getPrenume());
        }
    }

    @FXML
    private void onSave() {
        try {
            Utilizator value = user == null
                    ? new Utilizator(lastNameField.getText(), firstNameField.getText())
                    : new Utilizator(lastNameField.getText(), firstNameField.getText());
            if (user != null) value.setId(user.getId());
            if (user == null) service.addUtilizator(value);
            else service.updateUtilizator(value);
            saved = true;
            ((Stage) lastNameField.getScene().getWindow()).close();
        } catch (ValidationException e) {
            MessageAlert.showError((Stage) lastNameField.getScene().getWindow(),
                    "Validation error: " + e.getMessage());
        } catch (RepositoryException e) {
            MessageAlert.showError((Stage) lastNameField.getScene().getWindow(),
                    "Repository error: " + e.getMessage());
        } catch (ServiceException e) {
            MessageAlert.showError((Stage) lastNameField.getScene().getWindow(),
                    "Service error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            MessageAlert.showError((Stage) lastNameField.getScene().getWindow(),
                    "Invalid input: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        ((Stage) lastNameField.getScene().getWindow()).close();
    }

    /** @return {@code true} if the user was saved successfully */
    public boolean isSaved() { return saved; }
}
