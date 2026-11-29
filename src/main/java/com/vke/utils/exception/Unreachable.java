package com.vke.utils.exception;

import com.vke.utils.Infallible;

public class Unreachable extends RuntimeException {
    public Unreachable() {
        super("This path is unreachable");
    }

    public Unreachable(String why) {
        super(why);
    }

    public Unreachable(Infallible ignoreWillNotReach) {}
}
