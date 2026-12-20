package com.vke.core.ui.widgets;

import com.vke.core.file.deflate.decompress.BitUtils;
import com.vke.core.ui.Compositor;
import com.vke.core.ui.draw.BackgroundInstancer;
import com.vke.core.ui.geometry.Clip;
import com.vke.core.ui.geometry.Transform;
import com.vke.core.ui.style.WidgetProps;
import com.vke.core.ui.style.bg.Background;
import com.vke.core.ui.style.bg.BackgroundKey;
import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.Props;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;

public abstract class Widget {
    private static final int Z_LAYERS = 2;

    protected Transform transform;
    private final Compositor compositor;
    protected Background background;
    private BackgroundKey prevBackgroundKey;
    protected final Clip clip;

    public Widget(Compositor compositor, Props props) {
        this.compositor = compositor;
        this.clip = new Clip();

        applyProps(props);
    }

    public void applyProps(Props props) {
        if (props.get(WidgetProps.TRANSFORM) instanceof Some(Transform val)) {
            this.transform = Option.useIfNotNull(val).unwrapOr(Transform.IDENTITY);
        }

        if (props.get(WidgetProps.BACKGROUND) instanceof Some(Background val)) {
            this.background = val;
            BackgroundKey backgroundKey = Background.getKey(background);
            if (prevBackgroundKey != backgroundKey) {
                compositor.getBackgroundInstancer().backgroundChange(this, prevBackgroundKey, backgroundKey, background);
            }
            prevBackgroundKey = backgroundKey;
        }

        if (props.get(WidgetProps.Z) instanceof Some(Integer value)) {
            clip.z = value;
        }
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
        computeSize(clip);
    }

    public void computeSize(Clip dst) {

    }

    public Clip getClip() {
        return clip;
    }

    public void requestX(float x) {
        clip.x = x;
    }

    public void requestY(float y) {
        clip.y = y;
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
