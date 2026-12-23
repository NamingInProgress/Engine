package com.vke.core.ui.widgets;

import com.vke.core.ui.Compositor;
import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.widget.VirtualWidget;

import java.util.*;

public abstract class Container extends Widget {
    public static final Prop<List<VirtualWidget>> CHILDREN = new Prop<>("children", List.of(), Prop.VISUAL | Prop.LAYOUT);

    private final List<Widget> children;
    //private final Map<Object, Widget> maybeReuse;

    public Container(Compositor compositor) {
        super(compositor);

        this.children = new ArrayList<>();
        //this.maybeReuse = new HashMap<>();

        bind(CHILDREN, this::onChildrenChange);
    }

    private void onChildrenChange(List<VirtualWidget> vChildren) {
        Map<Object, Widget> keyedOld = new HashMap<>();
        List<Widget> unkeyedOld = new ArrayList<>();
        for (Widget old : children) {
            Object key = old.getKey();
            if (key == null) {
                unkeyedOld.add(old);
            } else {
                keyedOld.put(key, old);
            }
        }

        children.clear();
        for (VirtualWidget v : vChildren) {
            Widget reused = findReusable(v, keyedOld, unkeyedOld);
            if (reused != null) {
                reused.applyProps(v.getProps());
                children.add(reused);
            } else {
                children.add(getCompositor().createWidget(v));
            }
        }

        for (Widget leftover : keyedOld.values()) {
            leftover.free();
        }
        for (Widget leftover : unkeyedOld) {
            leftover.free();
        }
    }

    private Widget findReusable(VirtualWidget v, Map<Object, Widget> keyedOld, List<Widget> unkeyedOld) {
        Object key = v.getProps().getKey();
        if (key != null) {
            Widget candidate = keyedOld.get(key);
            if (candidate != null && candidate.getType() == v.getType()) {
                keyedOld.remove(key);
                return candidate;
            }
            return null;
        }

        for (Iterator<Widget> it = unkeyedOld.iterator(); it.hasNext(); ) {
            Widget candidate = it.next();
            if (candidate.getType() == v.getType()) {
                it.remove();
                return candidate;
            }
        }
        return null;
    }

    @Override
    public void free() {
        for (Widget child : children) {
            child.free();
        }
        //for (Widget value : maybeReuse.values()) {
        //    value.free();
        //}
        super.free();
    }
}
