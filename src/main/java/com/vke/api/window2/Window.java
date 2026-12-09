package com.vke.api.window2;

import org.joml.Vector2i;

public interface Window {

    void show();
    void requestClose();
    void cleanUp();

    CursorState getCursorState();
    void setCursorState(CursorState state);

    OpenWindowState getOpenState();
    void setOpenState(OpenWindowState state);


    int getWidth();
    int getHeight();

    /**
     * @return long - the combined width and height in the format of 4 MSB are the width, 4 LSB are the height
     */
    default long getSize() {
        return ((long) getWidth() << 32) | (getHeight() & 0xFFFFFFFFL);
    }

    default void setSize(Vector2i wh) { setSize(wh.x, wh.y); }
    void setSize(int width, int height);
    void setWidth(int width);
    void setHeight(int height);


    int getX();
    int getY();

    /**
     * @return long - the combined x and y position in the format of 4 MSB are x, 4 LSB are height
     */
    default long getPosition() {
        return ((long) getX() << 32) | (getY() & 0xFFFFFFFFL);
    }

    default void setPosition(Vector2i xy) {
        setPosition(xy.x, xy.y);
    }
    void setPosition(int x, int y);
    void setX(int x);
    void setY(int y);


    void setTitle(CharSequence title);
    CharSequence getTitle();

    void setRezizable(boolean resizable);
    boolean getResizable();

    void setDecorated(boolean decorated);
    boolean getDecorated();

    WindowId id();

    enum OpenWindowState {
        Minimized,
        Maximized,
        Normal, 
        Fullscreen
    }
    record WindowId(long value) {}
}
