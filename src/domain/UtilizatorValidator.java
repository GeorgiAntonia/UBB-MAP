package domain;

import exceptions.ValidationException;
import java.time.LocalDate;

/**
 * Validates user names and birth dates.
 */
public class UtilizatorValidator implements Validator<Utilizator> {
    /**
     * Validates a user entity.
     *
     * @param entity the user to validate
     * @throws ValidationException if a name is blank or the birthday is in the future
     * @throws IllegalArgumentException if {@code entity} is {@code null}
     */
    @Override
    public void validate(Utilizator entity) throws ValidationException {
        if (entity == null) {
            throw new IllegalArgumentException("The user cannot be null!");
        }
        StringBuilder errors = new StringBuilder();
        if (entity.getPrenume() == null || entity.getPrenume().trim().isEmpty()) {
            errors.append("First name cannot be empty.\n");
        }
        if (entity.getNume() == null || entity.getNume().trim().isEmpty()) {
            errors.append("Last name cannot be empty.\n");
        }
        if (entity.getBirthday() != null && entity.getBirthday().isAfter(LocalDate.now())) {
            errors.append("Birthday cannot be in the future.\n");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors.toString().trim());
        }
    }
}