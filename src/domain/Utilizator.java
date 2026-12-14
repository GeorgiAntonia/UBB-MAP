package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a social-network user.
 */
public class Utilizator extends Entity<Long> {
    private String prenume;
    private String nume;
    private LocalDate birthday;
    private final List<Utilizator> friends = new ArrayList<>();

    /**
     * Creates a user without a birthday.
     *
     * @param nume the last name
     * @param prenume the first name
     */
    public Utilizator(String nume, String prenume) {
        this(nume, prenume, null);
    }

    /**
     * Creates a user with an optional birthday.
     *
     * @param nume the last name
     * @param prenume the first name
     * @param birthday the birth date, or {@code null}
     */
    public Utilizator(String nume, String prenume, LocalDate birthday) {
        this.nume = nume;
        this.prenume = prenume;
        this.birthday = birthday;
    }

    /** @return the first name */
    public String getPrenume() {
        return prenume;
    }

    /**
     * Sets the first name.
     *
     * @param prenume the new first name
     */
    public void setPrenume(String prenume) {
        this.prenume = prenume;
    }

    /** @return the last name */
    public String getNume() {
        return nume;
    }

    /**
     * Sets the last name.
     *
     * @param nume the new last name
     */
    public void setNume(String nume) {
        this.nume = nume;
    }

    /** @return the birth date, or {@code null} if not specified */
    public LocalDate getBirthday() {
        return birthday;
    }

    /**
     * Sets the birth date.
     *
     * @param birthday the new birth date, or {@code null}
     */
    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    /** @return the mutable friend list */
    public List<Utilizator> getFriends() {
        return friends;
    }

    /** @return the mutable friend list */
    public List<Utilizator> getPrieteni() {
        return friends;
    }

    /**
     * Adds a friend if the friend is not {@code null} and is not already present.
     *
     * @param friend the friend to add
     */
    public void addPrieten(Utilizator friend) {
        if (friend != null && !friends.contains(friend)) {
            friends.add(friend);
        }
    }

    /**
     * Removes a friend from the in-memory friend list.
     *
     * @param friend the friend to remove
     */
    public void delPrieten(Utilizator friend) {
        friends.remove(friend);
    }

    @Override
    public String toString() {
        return "Utilizator{" +
                "id=" + getId() +
                ", prenume='" + prenume + '\'' +
                ", nume='" + nume + '\'' +
                ", birthday=" + birthday +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilizator that)) return false;
        return Objects.equals(getId(), that.getId())
                && Objects.equals(prenume, that.prenume)
                && Objects.equals(nume, that.nume)
                && Objects.equals(birthday, that.birthday);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), prenume, nume, birthday);
    }
}