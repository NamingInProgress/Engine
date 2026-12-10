package com.vke.core.window2;

import com.vke.api.window2.Action;
import com.vke.api.window2.CursorState;
import org.lwjgl.glfw.GLFW;

public class GlfwUtils {

    public static int fromCursorState(CursorState state) {
        return switch (state) {
            case Normal -> GLFW.GLFW_CURSOR_NORMAL;
            case Hidden -> GLFW.GLFW_CURSOR_HIDDEN;
            case Disabled -> GLFW.GLFW_CURSOR_DISABLED;
            case Captured -> GLFW.GLFW_CURSOR_CAPTURED;
        };
    }

    public static Action actionFromInt(int glfwAction) {
        return switch (glfwAction) {
            case GLFW.GLFW_RELEASE -> Action.Release;
            case GLFW.GLFW_PRESS -> Action.Press;
            case GLFW.GLFW_REPEAT -> Action.Repeat;
            default -> throw new IllegalArgumentException(glfwAction + " is not a valid glfw action.");
        };
    }

}
