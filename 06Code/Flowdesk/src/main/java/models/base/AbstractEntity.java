package models.base;

import models.contracts.IEntity;
import utils.Validation;

/**
 * Base abstraction for FlowDesk domain entities.
 * Encapsulates common identifier matching and forces concrete subclasses to provide
 * validation, type metadata, and display summaries.
 */
public abstract class AbstractEntity implements IEntity {

    public boolean hasSameId(String otherId) {
        return Validation.sameIdentifier(getId(), otherId);
    }

    @Override
    public abstract String getId();

    @Override
    public abstract void validate();

    @Override
    public abstract String getEntityType();

    @Override
    public abstract String getDisplaySummary();

    @Override
    public String toString() {
        return "[" + getEntityType() + " " + getId() + "] " + getDisplaySummary();
    }
}
