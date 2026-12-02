package view.base;

public interface IViewPanel {
    String getViewKey();

    String getViewTitle();

    void refreshData();

    void clearStatus();
}
