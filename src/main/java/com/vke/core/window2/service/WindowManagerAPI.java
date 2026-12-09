package com.vke.core.window2.service;

import com.vke.api.services2.ServiceAPI;
import com.vke.api.services2.ServiceImpl;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.utils.iter.Iter;

public class WindowManagerAPI extends ServiceAPI implements WindowManager {

    public WindowManagerAPI(ServiceImpl baseImpl) {
        super(baseImpl.getId(), baseImpl);
    }

    private GlfwWindowManager getImpl() {
        return getImplementation();
    }

    @Override
    public Window createWindow(WindowConfig config) {
        return getImpl().createWindow(config);
    }

    @Override
    public void destroyWindow(Window.WindowId id) {
        getImpl().destroyWindow(id);
    }

    @Override
    public Window getWindow(Window.WindowId id) {
        return getImpl().getWindow(id);
    }

    @Override
    public Iter<Window> getWindows() {
        return getImpl().getWindows();
    }

}
