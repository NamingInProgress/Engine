package com.vke.core.window2.service;

import com.vke.api.services2.PinnedService;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.utils.iter.Iter;

public interface WindowManager extends PinnedService {
    Window createWindow(WindowConfig config);
    void destroyWindow(Window.WindowId id);
    Window getWindow(Window.WindowId id);
    Iter<Window> getWindows();
}