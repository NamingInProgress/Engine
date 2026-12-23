package com.vke.core.ui.draw.widget;

import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;
import com.vke.core.ui.draw.widget.bg.Background;
import com.vke.core.ui.draw.widget.bg.BackgroundType;
import com.vke.core.ui.widgets.Widget;
import com.vke.utils.collection.ArrayRecycler2;

import java.util.*;

public class BackgroundInstancer {
    private final IdentityHashMap<BackgroundType, List<Widget>> sorted = new IdentityHashMap<>();
    private final ArrayRecycler2<Instance[]> clipRecycler = new ArrayRecycler2<>();

    public void backgroundChange(Widget widget, BackgroundType oldKey, BackgroundType newKey) {
        List<Widget> oldList = sorted.get(oldKey);
        if (oldList != null) {
            ListIterator<Widget> it = oldList.listIterator();
            while (it.hasNext()) {
                if (it.next() == widget) {
                    it.remove();
                    break;
                }
            }
        }
        if (newKey != BackgroundType.NULL_TYPE) {
            List<Widget> targetList = sorted.computeIfAbsent(newKey, _ -> new ArrayList<>());
            targetList.add(widget);
        }
    }

    public void drawBackgrounds(DrawCtx ctx) {
        for (var entry : sorted.entrySet()) {
            if (entry.getKey() == BackgroundType.NULL_TYPE) {
                continue;
            }
            List<Widget> widgets = entry.getValue();
            int widgetsLen = widgets.size();
            if (widgetsLen == 0) continue;
            Background.BackgroudnRenderer renderer = widgets.getFirst().getBackground().getRenderer();
            if (!renderer.isInit()) {
                renderer.init(ctx.system());
            }
            Instance[] instances = clipRecycler.obtain(widgets.size());
            for (int i = 0; i < widgetsLen; i++) {
                Widget widget = widgets.get(i);
                Background background = widget.getBackground();
                Clip clip = widget.getClip();
                Instance instance = instances[i];
                if (instance == null) {
                    instance = new Instance(background, clip);
                    instances[i] = instance;
                } else {
                    instance.background = background;
                    instance.clip = clip;
                }
            }
            renderer.draw(ctx, instances, widgetsLen);
        }
    }

    public static final class Instance {
        private Background background;
        private Clip clip;

        private Instance(Background background, Clip clip) {
            this.background = background;
            this.clip = clip;
        }

        public Background background() {
            return background;
        }

        public Clip clip() {
            return clip;
        }
    }
}
