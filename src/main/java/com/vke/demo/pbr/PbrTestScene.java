package com.vke.demo.pbr;

import com.vke.api.assets.r.R;
import com.vke.api.rendering.pbr.BaseLayer;
import com.vke.api.rendering.pbr.Material;
import com.vke.api.scene.Scene;
import com.vke.api.window2.CursorState;
import com.vke.api.window2.Window;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.color.RgbColor;
import com.vke.core.game.object.GameObject;
import com.vke.core.input.PressableState;
import com.vke.core.input.keyboard.Key;
import com.vke.core.input.keyboard.KeyboardInput;
import com.vke.core.input.service.InputManager;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.services2.Services;
import com.vke.impl.gameobject.CameraGameObject;
import com.vke.impl.gameobject.PointLightGameObject;
import com.vke.impl.gameobject.controller.FreecamController;
import com.vke.impl.gameobject.convenientapi.GameAudio;
import com.vke.impl.gameobject.convenientapi.GameMeshes;
import com.vke.impl.gameobject.convenientapi.GameObjects;
import com.vke.impl.rendering.debug.DebugContext;
import org.joml.Vector3f;

import java.io.IOException;
import java.util.List;

public class PbrTestScene extends Scene {

    private final int nrRows = 7;
    private final int nrColumns = 7;
    private final float spacing = 2.5f;

    private PressableState keyEsc;
    private PressableState keyToggleCursor;
    private PressableState keyLogCamera;
    private boolean lockedCursor = true;

    private CameraGameObject cam;

    public PbrTestScene(Identifier name, Context context) {
        super(name, context);
    }

    @Override
    public void onLoad() throws Exception {
        GameObject go, g1, g2, g3;
        go = GameObjects.staticMesh(context);
        g1 = GameObjects.staticMesh(context);
        g2 = GameObjects.staticMesh(context);

        GameMeshes.setMeshStatic(go, context.id("models/ball.obj"));
        GameMeshes.setMeshStatic(g1, context.id("models/support.obj"));
        GameMeshes.setMeshStatic(g2, context.id("models/ring.obj"));

        GameMeshes.setMaterialStatic(go, "materials/ball_base");
        GameMeshes.setMaterialStatic(g1, "materials/support");
        GameMeshes.setMaterialStatic(g2, "materials/ring");

//        go = GameObjects.staticMesh(context);
//        GameMeshes.setMaterialStatic(go, "vke:materials/default2");
//        g3 = GameObjects.staticMesh(context);
//        g3.getTransform().setXYZ(0, 0, -3);

//        GameMeshes.setMeshStatic(go, "sphere.obj");
//
//        BaseLayer base = new BaseLayer(RgbColor.WHITE, BaseLayer.ALBEDO, BaseLayer.NORMAL, BaseLayer.METALLIC_ROUGHNESS, BaseLayer.METALLIC_ROUGHNESS, BaseLayer.OCCLUSION, BaseLayer.EMISSIVE, BaseLayer.SPECULAR);
//
//        for (int row = 0; row < nrRows; ++row) {
//            for (int col = 0; col < nrColumns; ++col) {
//                BaseLayer m = (BaseLayer) base.copy();
//                GameObject g = go.duplicate();
//
//                m.roughnessScale = Math.clamp((float)col / (float)nrColumns, 0.05f, 1.0f);
//                m.metallicScale = (float)row / (float)nrRows;
//
//                Material mat = new Material(List.of(m));
//                getRenderSystem().materialManager().registerMaterial(mat);
//
//                if (row == 0 && col == 0) {
//                    GameMeshes.setMaterialStatic(g, "vke:materials/rust_ball");
//                } else {
//                    GameMeshes.setMaterialStatic(g, mat);
//                }
//
//                g.getTransform().setXYZ(
//                        (float)(col - (nrColumns / 2)) * spacing,
//                        (float)(row - (nrRows / 2)) * spacing,
//                        -2.0f);
//            }
//        }
//
//        go.destroy();

        PointLightGameObject lightBase = new PointLightGameObject(context);
        lightBase.spawn();
        lightBase.setColor(3, 3, 3);
        lightBase.setIntensity(100);

        Vector3f[] positions = new Vector3f[]{
                new Vector3f(-10,  10, 10),
                new Vector3f( 10,  10, 10),
                new Vector3f(-10, -10, 10),
                new Vector3f( 10,  -10, 10)
        };

        for (Vector3f position : positions) {
            PointLightGameObject light = lightBase.duplicate();
            light.getTransform().setPosition(position);
        }

        lightBase.destroy();

//        getEnvironment().setEnvironmentMap("cubemaps/something.png");
        getEnvironment().setEnvironmentMap("cubemaps/output.exr");
//        getEnvironment().setEnvironmentMap("Blobbies.exr");
        setupInputAndCamera();
    }

    private void setupInputAndCamera() {
        cam = new CameraGameObject(context);
        cam.spawn();
        cam.setIsOrtho(false);
        cam.control(new FreecamController(context));

        cam.getTransform().setXYZ(0, 0, 0);
        cam.getTransform().setRotationXYZ(0, -90, 0);

        GameAudio.setEar(cam);

        getRenderSystem().frameDataManager().setCamera(cam);

        InputManager input = context.service(Services.INPUT_MANAGER);
        KeyboardInput keyboard = input.keyboard();
        keyToggleCursor = keyboard.key(Key.T);
        keyEsc = keyboard.key(Key.ESCAPE);
        keyLogCamera = keyboard.key(Key.J);

        Window window = context.getEngine().getWindow();
        keyboard.key(Key.F11).listen(newState -> {
            if (newState == PressableState.State.JustPressed) {
                Window.OpenWindowState winState = window.getOpenState();
                if (winState != Window.OpenWindowState.Fullscreen) {
                    winState = Window.OpenWindowState.Fullscreen;
                } else {
                    winState = Window.OpenWindowState.Normal;
                }
                window.setOpenState(winState);
            }
        });
    }

    @Override
    public void onPrepareRendering(GraphContext context) {
        handleInput();

        DebugContext.arrow(new Vector3f(0, 0, 0), new Vector3f(1, 0, 0), RgbColor.RED);
        DebugContext.arrow(new Vector3f(0, 0, 0), new Vector3f(0, 1, 0), RgbColor.GREEN);
        DebugContext.arrow(new Vector3f(0, 0, 0), new Vector3f(0, 0, 1), RgbColor.BLUE);
    }

    private void handleInput() {
        if (keyEsc.isPressed()) {
            this.context.getEngine().getWindow().requestClose();
        }

        if (keyToggleCursor.wasJustPressed()) {
            Window window = context.getEngine().getWindow();
            if (lockedCursor) {
                window.setCursorState(CursorState.Normal);
            } else {
                window.setCursorState(CursorState.Disabled);
            }
            lockedCursor = !lockedCursor;
        }

        if (keyLogCamera.wasJustPressed()) {
            System.out.println("Camera position: " + cam.getTransform().getPosition());
            System.out.println("Camera rotaton: " + cam.getTransform().getRotation());
        }
    }
}
