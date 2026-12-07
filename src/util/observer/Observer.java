package util.observer;

/** Receives events from an observable subject. */
@FunctionalInterface
public interface Observer<E extends Event> {
    /**
     * Handles an emitted event.
     *
     * @param event the event to process
     */
    void update(E event);
}
