package com.runtimedynamic.view;

public interface IViewPanel {
    String getViewKey();

    String getViewTitle();

    void refreshData();

    void clearStatus();
}
