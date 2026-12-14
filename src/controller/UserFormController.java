package controller;

import domain.Utilizator;
import exceptions.RepositoryException;
import exceptions.ServiceException;
import exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import service.UtilizatorService;
import util.MessageAlert;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

/** Controller for adding or editing one user. */
public class UserFormController {
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final List<DateTimeFormatter> ACCEPTED_DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ISO_LOCAL_DATE);

    @FXML private TextField lastNameField;
    @FXML private TextField firstNameField;
    @FXML private DatePicker birthdayPicker;

    private UtilizatorService service;
    private Utilizator user;
    private boolean saved;

    @FXML
    private void initialize() {
        birthdayPicker.setEditable(true);
        birthdayPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : DISPLAY_DATE_FORMAT.format(date);
            }

            @Override
            public LocalDate fromString(String value) {
                return parseBirthday(value);
            }
        });
    }

    static LocalDate parseBirthday(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String input = value.trim();
        for (DateTimeFormatter format : ACCEPTED_DATE_FORMATS) {
            try {
                return LocalDate.parse(input, format);
            } catch (DateTimeParseException ignored) {
                // Try the next supported input format.
            }
        }
        throw new DateTimeParseException(
                "Birthday must use dd.MM.yyyy, dd/MM/yyyy, or yyyy-MM-dd.",
                input, 0);
    }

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
            birthdayPicker.setValue(user.getBirthday());
        }
    }

    @FXML
    private void onSave() {
        try {
            birthdayPicker.commitValue();
            LocalDate birthday = birthdayPicker.getValue();
            if (birthday == null) {
                MessageAlert.showError((Stage) lastNameField.getScene().getWindow(),
                        "Invalid input: Birthday is required.");
                return;
            }

            Utilizator value = new Utilizator(
                    lastNameField.getText(),
                    firstNameField.getText(),
                    birthday);
            if (user != null) value.setId(user.getId());
            if (user == null) service.addUtilizator(value);
            else service.updateUtilizator(value);
            saved = true;
            ((Stage) lastNameField.getScene().getWindow()).close();
        } catch (DateTimeParseException e) {
            MessageAlert.showError((Stage) lastNameField.getScene().getWindow(),
                    "Invalid input: Birthday must use dd.MM.yyyy, dd/MM/yyyy, or yyyy-MM-dd.");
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