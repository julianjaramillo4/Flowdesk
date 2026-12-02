package models.contracts;

import exceptions.ValidationException;

/**
 * Contract for domain objects capable of validating their internal invariants.
 */
public interface IValidatable {
    void validate();

    default boolean isValid() {
        try {
            validate();
            return true;
        } catch (ValidationException exception) {
            return false;
        }
    }
}
