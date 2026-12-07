package util.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Base subject for observer notifications. */
public class Observable<E extends Event> {
    private final List<Observer<E>> observers = new CopyOnWriteArrayList<>();

    /**
     * Registers an observer.
     *
     * @param observer the observer to add
     */
    public void addObserver(Observer<E> observer) {
        if (observer == null) throw new IllegalArgumentException("The observer cannot be null!");
        observers.add(observer);
    }

    /**
     * Removes a registered observer.
     *
     * @param observer the observer to remove
     */
    public void removeObserver(Observer<E> observer) {
        if (observer != null) observers.remove(observer);
    }

    /**
     * Sends an event to all registered observers.
     *
     * @param event the event to emit
     */
    protected void notifyObservers(E event) {
        observers.forEach(observer -> observer.update(event));
    }
}
