package com.vke.core.ui.vdom;

public interface WidgetComponent {
    void onBind(Binder binder);
    void onUnbind(Binder binder);
}
