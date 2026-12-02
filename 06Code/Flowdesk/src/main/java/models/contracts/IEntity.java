package models.contracts;

public interface IEntity extends IIdentifiable, IValidatable {
    String getEntityType();

    String getDisplaySummary();
}
