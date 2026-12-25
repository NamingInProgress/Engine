package com.vke.core.rendering2.vulkan;

import com.vke.api.rendering2.RenderSystem;
import com.vke.core.VkeProperties;
import com.vke.utils.Utils;

public class FrameCounter {

    private final RenderSystem sys;
    private final int framesInFlight;

    private int currentFrame;
    private int frameIndex;

    public FrameCounter(RenderSystem sys) {
        this.sys = sys;
        this.framesInFlight = Utils.getPropertyOrDefault(sys, VkeProperties.ENGINE_FRAMES_IN_FLIGHT, 3, (i) -> {
            if (i < 0 || i >= 5) {
                VkeProperties.LOGGER.warn("VKE property %s was set to an invalid value (%d). It will be reset to the default (3)",
                        VkeProperties.ENGINE_FRAMES_IN_FLIGHT, i);
                return 3;
            }

            if (i != 3) {
                VkeProperties.LOGGER.info("Using custom number of frames in flight (%d)", i);
            }
            return null;
        });
        sys.blockProperty(VkeProperties.ENGINE_FRAMES_IN_FLIGHT);
    }

    public void nextFrame() {
        currentFrame++;
        frameIndex = (frameIndex + 1) % framesInFlight;
    }

    public int getFramesInFlight() {
        return framesInFlight;
    }

    public int getCurrentFrame() {
        return currentFrame;
    }

    public int getFrameIndex() {
        return frameIndex;
    }
}
