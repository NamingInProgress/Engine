package com.vke.core;

import com.vke.api.app.Namespace;
import com.vke.api.logger.Logger;
import com.vke.api.services2.ScopedServiceImpl;
import com.vke.api.services2.Service;
import com.vke.api.services2.ServiceAPI;
import com.vke.core.framable.service.FramableManager;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.services2.Services;
import com.vke.utils.Infallible;
import org.jetbrains.annotations.NotNull;

public abstract class Context implements Namespace {
    private final Namespace namespace;
    private final Logger logger;

    Context(Namespace namespace) {
        this.namespace = namespace;
        this.logger = LoggerFactory.get(namespace.getName());
    }

    public Logger getLogger() {
        return logger;
    }

    public @NotNull Infallible throwException(Throwable e, String where) {
        getLogger().fatal("Fatal exception at %s", where);
        throw new RuntimeException(e);
    }

    @Override
    public String getName() {
        return namespace.getName();
    }

    @Override
    public Identifier id(String value) {
        return namespace.id(value);
    }

    @Override
    public FileIdentifier fid(String value) {
        Identifier id = namespace.id(value);
        return new FileIdentifier(false, id, "./assets");
    }

    public abstract VKEngine getEngine();

    public void setProperty(String name, Object value) {
        getEngine().setProperty(name, value);
    }

    public void setProperty(String name) {
        setProperty(name, true);
    }

    public <T> T getProperty(String name) {
        return getEngine().getProperty(name);
    }

    public boolean hasProperty(String name) {
        Object val = getProperty(name);
        return switch (val) {
            case Boolean _ -> (boolean) val;
            case String _ -> "true".equals(val);
            case Integer _ -> (int) val != 0;
            case null, default -> false;
        };
    }

    public void blockProperty(String name) {
        getEngine().blockProperty(name);
    }

    @SuppressWarnings("unchecked")
    public <T extends Service> T service(String key) {
        Service service = getEngine().getServiceManager().service(key);
        if (service instanceof ServiceAPI api) {
            if (api.getImplementation() instanceof ScopedServiceImpl<?> scopedService) {
                return (T) scopedService.getScoped(this);
            }
        }
        return (T) service;
    }

    public void runOnNextFrameSync(Runnable runnable) {
        FramableManager framableManager = service(Services.FRAMABLE_MANAGER);
        framableManager.runOnNextFrameSync(runnable);
    }
}
