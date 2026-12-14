package controller;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserFormControllerTest {
    @Test
    void birthdayParserAcceptsAllSupportedFormats() {
        LocalDate expected = LocalDate.of(2000, 12, 31);

        assertEquals(expected, UserFormController.parseBirthday("31.12.2000"));
        assertEquals(expected, UserFormController.parseBirthday("31/12/2000"));
        assertEquals(expected, UserFormController.parseBirthday("2000-12-31"));
    }

    @Test
    void birthdayParserRejectsInvalidDatesAndAcceptsBlankValues() {
        assertThrows(DateTimeParseException.class,
                () -> UserFormController.parseBirthday("31.02.2000"));
        assertNull(UserFormController.parseBirthday("  "));
    }
}
