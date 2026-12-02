package models.contracts;

/**
 * Core domain entity contract demonstrating interface inheritance.
 * Combines identity and validation contracts with a human-readable summary.
 */
public interface IEntity extends IIdentifiable, IValidatable {
    String getEntityType();

    String getDisplaySummary();
}
