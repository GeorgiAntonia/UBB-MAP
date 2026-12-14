package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UtilizatorTest {
    @Test
    void constructorTakesLastNameBeforeFirstName() {
        Utilizator user = new Utilizator("Popescu", "Ana");

        assertEquals("Popescu", user.getNume());
        assertEquals("Ana", user.getPrenume());
    }
}
