package com.vke.core.window2.service;

import com.vke.api.rendering2.window.WindowRendererBridge;
import com.vke.api.services2.PinnedService;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.utils.iter.Iter;

public interface WindowManager extends PinnedService {
    WindowRendererBridge getBridge(String rendererType);
    void registerBridge(String rendererType, WindowRendererBridge bridge);

    Window createWindow(WindowConfig config);
    void destroyWindow(Window.WindowId id);
    Window getWindow(Window.WindowId id);
    Iter<Window> getWindows();

    boolean isWindowValid(Window.WindowId id);
    boolean shouldClose();
}