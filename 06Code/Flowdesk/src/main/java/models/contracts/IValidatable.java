package models.contracts;

import exceptions.ValidationException;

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
