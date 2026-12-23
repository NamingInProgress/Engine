package com.vke.core.ui.widgets;

import com.vke.core.file.deflate.decompress.BitUtils;
import com.vke.core.ui.Compositor;
import com.vke.core.ui.geometry.Clip;
import com.vke.core.ui.style.WidgetProps;
import com.vke.core.ui.draw.widget.bg.Background;
import com.vke.core.ui.draw.widget.bg.BackgroundType;
import com.vke.core.ui.vdom.ActiveProps;
import com.vke.core.ui.vdom.Binder;
import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.Props;
import com.vke.core.ui.vdom.widget.WidgetType;
import com.vke.utils.io.Disposable;

import java.util.function.Consumer;

public abstract class Widget implements Disposable, Binder {
    private static final int Z_LAYERS = 2;

    private Object key;
    private final ActiveProps props;
    private WidgetType<?> type;

    private final Compositor compositor;
    protected Background background;
    private BackgroundType prevBackgroundType;
    protected final Clip clip;

    public Widget(Compositor compositor) {
        this.compositor = compositor;
        this.props = new ActiveProps(this);

        bind(WidgetProps.BACKGROUND, newKey -> {
            if (prevBackgroundType != newKey) {
                compositor.getBackgroundInstancer().backgroundChange(this, prevBackgroundType, newKey);
                prevBackgroundType = newKey;
                if (background != null) {
                    background.onUnbind(this);
                }
                background = newKey.factory().get();
                background.onBind(this);
            }
        });

        bind(WidgetProps.Z, z -> getClip().z = z);
        bind(WidgetProps.RADIUS_TL_X, f -> getClip().tlX = f);
        bind(WidgetProps.RADIUS_TR_X, f -> getClip().trX = f);
        bind(WidgetProps.RADIUS_BR_X, f -> getClip().brX = f);
        bind(WidgetProps.RADIUS_BL_X, f -> getClip().blX = f);
        bind(WidgetProps.RADIUS_TL_Y, f -> getClip().tlY = f);
        bind(WidgetProps.RADIUS_TR_Y, f -> getClip().trY = f);
        bind(WidgetProps.RADIUS_BR_Y, f -> getClip().brY = f);
        bind(WidgetProps.RADIUS_BL_Y, f -> getClip().blY = f);

        this.clip = new Clip();
    }

    public void setKey(Object key) {
        this.key = key;
    }

    public Object getKey() {
        return key;
    }

    @Override
    public <T> void bind(Prop<T> prop, Consumer<T> cons) {
        props.bind(prop, cons);
    }

    @Override
    public void unbind(Prop<?> prop) {
        props.unbind(prop);
    }

    public void onPropChanged(Prop<?> prop) {
        makeDirty(prop.getInvalidates());
    }

    public void makeDirty(int flags) {
        if (BitUtils.bitsContains(flags, Prop.VISUAL)) {
            makeVisualDirty();
        }
        if (BitUtils.bitsContains(flags, Prop.LAYOUT)) {
            makeLayoutDirty();
        }
    }

    public void makeVisualDirty() {

    }

    public void makeLayoutDirty() {

    }

    public void computeSize(Clip dst) {

    }

    public Clip getClip() {
        return clip;
    }

    public WidgetType<?> getType() {
        return type;
    }

    public void setType(WidgetType<?> type) {
        this.type = type;
    }

    @Override
    public void free() {
        if (background != null) {
            background.onUnbind(this);
        }
        compositor.getBackgroundInstancer().backgroundChange(this, prevBackgroundType, BackgroundType.NULL_TYPE);
        props.free();
    }

    public void applyProps(Props props) {
        this.props.update(props);
    }

    public Compositor getCompositor() {
        return compositor;
    }

    public Background getBackground() {
        return background;
    }

    public int getZ(ZLayer layer) {
        return clip.z * Z_LAYERS + layer.offset;
    }

    public enum ZLayer {
        Background(0),
        Content(1);

        private final int offset;

        ZLayer(int offset) {
            this.offset = offset;
        }
    }
}
