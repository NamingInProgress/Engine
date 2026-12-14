package com.vke;

import com.vke.api.event2.EventBus;
import com.vke.api.parsing.schema.SchemaMismatchException;
import com.vke.api.window.WindowCreateInfo;
import com.vke.core.CrashHandler;
import com.vke.core.EngineCreateInfo;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.logger.CoreLogger;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.scene.SceneApp;
import com.vke.core.services2.Services;
import com.vke.core.ui.signal.RWSignal;
import com.vke.core.ui.signal.Signals;
import com.vke.core.ui.vdom.Binding;
import com.vke.utils.Stopwatch;

import java.io.IOException;
import java.util.List;

import static com.vke.core.ui.widgets.Widgets.*;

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

        CrashHandler.openDialog("Hello error dialog", 0);
        if (true) return;


        EngineCreateInfo createInfo = new EngineCreateInfo("CUBE", "vke");
        createInfo.releaseMode = false;
        createInfo.windowCreateInfo = new WindowCreateInfo("BEAR test!");

        VKEngine engine = new VKEngine(createInfo);
        EventBus ev = engine.service(Services.EVENT_BUS);
//        ev.register(new DebugLogFeature());
//        ev.register(new DebugMemoryTrackingFeature());
        //engine.PROFILER = engine.service(Services.PROFILER);

        engine.setProperty(VkeProperties.WM_TRACE_LOGGER);
        engine.setProperty(VkeProperties.EVENT_BUS_TRACE_LOGGER, "false");
        engine.setProperty(VkeProperties.DISABLE_CHECKSUMS);
//        engine.setProperty(VkeProperties.ASSETS_TRACE_LOGGER);

        STOPWATCH.start();
        engine.start(new SceneApp("main"));
//        RenderDoc.free();

        RWSignal<List<String>> strings = Signals.rw(List.of("a", "b", "c"));
        RWSignal<String> prefix = Signals.rw("item: ");

        var row = row(each(strings, s ->
                label(Binding.of(prefix.map(pref -> pref + s)))
        ));
    }
}