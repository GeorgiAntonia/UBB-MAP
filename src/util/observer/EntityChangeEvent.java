package util.observer;

/** Describes an entity modification. */
public class EntityChangeEvent<E> implements Event {
    /** Types of entity changes. */
    public enum Type { ADD, UPDATE, DELETE }

    private final Type type;
    private final E entity;

    /**
     * Creates an entity-change event.
     *
     * @param type the type of change
     * @param entity the affected entity
     */
    public EntityChangeEvent(Type type, E entity) {
        this.type = type;
        this.entity = entity;
    }

    /** @return the type of change */
    public Type getType() { return type; }

    /** @return the affected entity */
    public E getEntity() { return entity; }
}
