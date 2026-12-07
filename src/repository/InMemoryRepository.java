package repository;

import exceptions.ValidationException;
import domain.Validator;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;


/**
 * Stores validated entities in a hash map in memory.
 *
 * @param <ID> the identifier type
 * @param <E> the entity type
 */
public class InMemoryRepository<ID, E> implements Repository<ID, E> {
    private Validator<E> validator;
    Map<ID, E> entities;
    private final Function<E, ID> keyExtractor;
    private final Consumer<E> idAssigner;

    /**
     * Creates an empty repository using the supplied validator.
     *
     * @param validator the validator used
     */
    /**
     * Creates an empty repository using the supplied validator and key extractor.
     *
     * @param validator the validator used
     * @param keyExtractor extracts the repository key
     */
    public InMemoryRepository(Validator<E> validator, Function<E, ID> keyExtractor) {
        this(validator, keyExtractor, null);
    }

    /**
     * Creates an empty repository and optionally assigns IDs before storing entities.
     *
     * @param validator the validator used
     * @param keyExtractor extracts the repository key
     * @param idAssigner assigns an ID when an entity does not yet have one
     */
    public InMemoryRepository(Validator<E> validator, Function<E, ID> keyExtractor, Consumer<E> idAssigner) {
        this.validator = validator;
        this.keyExtractor = keyExtractor;
        this.idAssigner = idAssigner;
        entities = new HashMap<>();
    }

    /**
     * Finds an entity by ID.
     *
     * @param id the ID to search for
     * @return the matching entity, or {null} if no entity has that ID
     * @throws IllegalArgumentException if {id} is {null}
     */
    @Override
    public E findOne(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("The ID cannot be null!");
        }
        return entities.get(id);
    }

    /**
     * Returns a view of all stored entities.
     *
     * @return all stored entities
     */
    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    /**
     * Validates and stores an entity if its ID is not already present.
     *
     * @param entity the entity to store
     * @return {null} if stored; otherwise, the entity whose ID already exists
     * @throws IllegalArgumentException if {entity} is {null}
     * @throws ValidationException if the entity fails validation
     */
    @Override
    public E save(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity cannot be null!");
        }
        validator.validate(entity);
        assignIdIfMissing(entity);
        ID key = keyExtractor.apply(entity);
        if (entities.containsKey(key)) {
            return entities.get(key);
        }
        entities.put(key, entity);
        return null;
    }

    /**
     * Removes an entity by ID.
     *
     * @param id the ID of the entity to remove
     * @return the removed entity, or {null} if no entity has that ID
     * @throws IllegalArgumentException if {id} is {null}
     */
    @Override
    public E delete(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("The ID cannot be null!");
        }
        return entities.remove(id);
    }

    /**
     * Validates and replaces the entity with the same ID.
     *
     * @param entity the replacement entity
     * @return {null} if updated; otherwise, the entity because its ID was not found
     * @throws IllegalArgumentException if {entity} is {null}
     * @throws ValidationException if the entity fails validation
     */
    @Override
    public E update(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity cannot be null!");
        }
        validator.validate(entity);
        ID key = keyExtractor.apply(entity);
        if (entities.containsKey(key)) {
            entities.put(key, entity);
            return null;
        }
        return entity;
    }

    /**
     * Assigns an ID when an entity has no key and an ID assigner is configured.
     *
     * @param entity the entity to update
     */
    protected void assignIdIfMissing(E entity) {
        if (idAssigner != null && keyExtractor.apply(entity) == null) {
            idAssigner.accept(entity);
        }
    }
}