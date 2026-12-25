package com.vke;

import com.vke.api.app.App;
import com.vke.api.event2.EventBus;
import com.vke.api.parsing.schema.SchemaMismatchException;
import com.vke.api.window.WindowCreateInfo;
import com.vke.core.EngineCreateInfo;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.logger.CoreLogger;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.profiler.AppTimer;
import com.vke.core.rendering.vulkan.debug.DebugMemoryTrackingFeature;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.core.scene.SceneApp;
import com.vke.core.services2.Services;
import com.vke.utils.Infallible;
import com.vke.utils.Stopwatch;
import com.vke.utils.Utils;
import org.lwjgl.vulkan.VK14;
import pl.epsi.jenderdoc.CaptureOption;
import pl.epsi.jenderdoc.JenderDoc;
import pl.epsi.jenderdoc.RenderDoc;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public class Main {
    public static final Stopwatch STOPWATCH = new Stopwatch();
    public static final CoreLogger LOG = LoggerFactory.get("VkEngine");

    public static void main(String[] args) throws InterruptedException, IOException, SchemaMismatchException {
//        System.los ad("/usr/lib/librenderdoc.so");
//        JenderDoc.init();
//        RenderDoc.captureOption(CaptureOption.RefAllResources, 1);
//        RenderDoc.captureOption(CaptureOption.CaptureAllCmdLists, 1);
//        RenderDoc.captureOption(CaptureOption.CaptureCallstacks, 1);
//        RenderDoc.captureOption(CaptureOption.SaveAllInitials, 1);
//        RenderDoc.captureOption(CaptureOption.ApiValidation, 1);
        //Infallible a = Utils.Infallable();
        //System.out.println(a);


        EngineCreateInfo createInfo = new EngineCreateInfo("CUBE", "vke");
        createInfo.releaseMode = false;
        createInfo.windowCreateInfo = new WindowCreateInfo("BEAR test!");

        VKEngine engine = new VKEngine(createInfo);
        EventBus ev = engine.service(Services.EVENT_BUS);
//        ev.register(new DebugLogFeature());
//        ev.register(new DebugMemoryTrackingFeature());
        //engine.PROFILER = engine.service(Services.PROFILER);

        engine.setProperty(VkeProperties.WM_TRACE_LOGGER);
        engine.setProperty(VkeProperties.EVENT_BUS_TRACE_LOGGER, false);
        engine.setProperty(VkeProperties.DISABLE_CHECKSUMS);
//        engine.setProperty(VkeProperties.ASSETS_TRACE_LOGGER);
        engine.setProperty(VkeProperties.USE_EXPERIMENTAL_VULKAN_2);
        engine.setProperty(VkeProperties.VULKAN_VALIDATION_LAYERS);
//        engine.setProperty(VkeProperties.VULKAN_VALIDATION_BEST_PRACTICES);
//        engine.setProperty(VkeProperties.VULKAN_VALIDATION_DEBUG_PRINTF);
//        engine.setProperty(VkeProperties.VULKAN_VALIDATION_GPU_ASSISTED);
//        engine.setProperty(VkeProperties.VULKAN_VALIDATION_SYNCHRONIZATION);
        STOPWATCH.start();
//        engine.start(new SceneApp("main"));
        engine.start(new App() {
            private AppTimer timer;
            @Override
            public void onInit(VKEngine engine) {
                timer = new AppTimer();
            }

            @Override
            public void onDraw() {
                if (timer.onFrameComplete(AppTimer.DEFAULT_TEST_INTERVAL_BEING_THE_DURATION_OF_9192631770_PERIODS_OF_THE_RADIATION_CORRESPONDING_TO_THE_TRANSITION_BETWEEN_THE_TWO_HYPERFINE_LEVELS_OF_THE_GROUND_STATE_OF_THE_CAESIUM_133_ATOM_EXPRESSED_IN_MILLISECONDS)) {
                    System.out.println(timer.fps());
                }
                timer.onFrameStart();
            }

            @Override
            public String getName() {
                return "";
            }

            @Override
            public void free() {

            }
        });
//        RenderDoc.free();
    }
}