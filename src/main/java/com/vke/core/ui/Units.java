package com.vke.core.ui;

public class Units {
    public static int ms(int millis) {
        return millis;
    }

    public static int s(float seconds) {
        return (int) (seconds * 1000);
    }

    public static int min(float minutes) {
        return s(minutes * 60);
    }
}
