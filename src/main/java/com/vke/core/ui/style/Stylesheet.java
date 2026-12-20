package com.vke.core.ui.style;

import com.vke.core.ui.vdom.PropMod;
import com.vke.core.ui.vdom.Props;

import java.util.ArrayList;
import java.util.List;

public class Stylesheet implements PropMod {
    private final List<PropMod> mods = new ArrayList<>();

    public Stylesheet with(PropMod mod) {
        this.mods.add(mod);
        return this;
    }

    @Override
    public void apply(Props props) {
        for (PropMod mod : mods) {
            mod.apply(props);
        }
    }
}
