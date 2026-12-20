package com.vke.core.ui.draw;

import com.vke.core.ui.geometry.Clip;
import com.vke.core.ui.style.bg.Background;
import com.vke.core.ui.style.bg.BackgroundKey;
import com.vke.core.ui.widgets.Widget;
import com.vke.utils.collection.ArrayRecycler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.ListIterator;

public class BackgroundInstancer {
    private final IdentityHashMap<BackgroundKey, WidgetsAndBackground> sorted = new IdentityHashMap<>();
    private final ArrayRecycler<Clip[]> clipRecycler = new ArrayRecycler<>();

    public void backgroundChange(Widget widget, BackgroundKey oldKey, BackgroundKey newKey, Background newBg) {
        WidgetsAndBackground old = sorted.get(oldKey);
        if (old != null) {
            List<Widget> oldList = old.widgets();
            ListIterator<Widget> it = oldList.listIterator();
            while (it.hasNext()) {
                if (it.next() == widget) {
                    it.remove();
                    break;
                }
            }
        }
        if (newKey != BackgroundKey.NULL_KEY) {
            WidgetsAndBackground target = sorted.computeIfAbsent(newKey, _ -> new WidgetsAndBackground(newBg));
            List<Widget> targetList = target.widgets();
            targetList.add(widget);
        }
    }

    public void drawBackgrounds(DrawCtx ctx) {
        for (var entry : sorted.entrySet()) {
            WidgetsAndBackground value = entry.getValue();
            Background background = value.background();
            if (!background.isInit()) {
                try {
                    background.init(ctx.system());
                } catch (IOException e) {
                    ctx.system().throwException(e, "initializing a background of type " + background.getClass());
                }
            }

            List<Widget> widgets = value.widgets();
            Clip[] clips = clipRecycler.obtain(widgets.size());
            for (int i = 0; i < widgets.size(); i++) {
                clips[i] = widgets.get(i).getClip();
            }
            background.draw(ctx, clips, widgets.size());
            clipRecycler.recycle(clips);
        }
    }

    private record WidgetsAndBackground(List<Widget> widgets, Background background) {
        private WidgetsAndBackground(Background background) {
            this(new ArrayList<>(), background);
        }
    }
}
