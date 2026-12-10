package com.vke.impl.gameobject;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.window2.Window;
import com.vke.core.Context;
import com.vke.core.ecs.CRef;
import com.vke.core.ecs.component.mask.ComponentMask;
import com.vke.core.game.object.AbstractGameObject;
import com.vke.core.game.object.GameObject;
import com.vke.core.game.object.GameObjectTransform;
import com.vke.core.game.object.RestrictedGameObject;
import com.vke.core.services2.Services;
import com.vke.core.window2.WindowEvents;
import com.vke.impl.ecs.TransformC;
import com.vke.impl.ecs.camera.CameraC;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class CameraGameObject extends AbstractGameObject implements RestrictedGameObject, EventListener {
    private static final Vector3f NEG_Z = new Vector3f(0, 0, -1);
    private static final int[] CONST_IDS = new int[] { TransformC.ID, CameraC.ID };

    private CRef<CameraC> cameraComponentRef;
    private Matrix4f projMatrix;

    public CameraGameObject(Context ctx) {
        super(ctx);

        EventBus eventBus = ctx.service(Services.EVENT_BUS);
        eventBus.register(this);
    }

    @Override
    protected ComponentMask createMask() {
        return ComponentMask.of(CameraC.ID);
    }

    @Override
    public void onSpawned() {
        this.cameraComponentRef = ecs.obtainComponentReference(entityId, CameraC.ID);
        Window window = ctx.getEngine().getWindow();
        //onWindowResize(new WindowResizeEvent(window, window.getWidth(), window.getHeight()));
        onFramebufferResized(new WindowEvents.FramebufferResizedEvent(window, window.getFbWidth(), window.getFbHeight(),
                window.getFbWidth(), window.getFbHeight()));
    }

    @SubscribeEvent
    public void onFramebufferResized(WindowEvents.FramebufferResizedEvent event) {
        if (event.width() == 0 || event.height() == 0) return;
        //PLEASE BRO I hate these one-liners with the generic
        RenderSystem sys = ctx.<Renderer>service(Services.RENDERER).renderSystem();
        CameraC c = cameraComponentRef.getComponent();
        int idx = cameraComponentRef.getIndex();
        if (!c.isOrtho[idx]) {
            projMatrix = new Matrix4f()
                    .perspective(c.fov[idx], (float) event.width() / event.height(), c.nearPlane[idx], c.farPlane[idx], sys.zZeroToOne());
        } else {
            float halfWidth = event.width() / 2.0f / c.zoom[idx];
            float halfHeight = event.height() / 2.0f / c.zoom[idx];

            projMatrix = new Matrix4f()
                    .ortho(-halfWidth, halfWidth, -halfHeight, halfHeight, c.nearPlane[idx], c.farPlane[idx], sys.zZeroToOne());
        }
    }

    @Override
    protected GameObject createFromSpawnedEntity(int entity) {
        CameraGameObject n = new CameraGameObject(ctx);
        n.entityId = entity;
        n.projMatrix = new Matrix4f(projMatrix);
        return n;
    }

    @Override
    public int[] getFixedComponents() {
        return CONST_IDS;
    }

    public Matrix4f getProjectionMatrix() {
        return projMatrix;
    }

    public void getViewMatrixInvert(Matrix4f viewMatrix) {
        GameObjectTransform t = getTransform();
        t.getWorldMatrix(viewMatrix);
    }

    public void setIsOrtho(boolean ortho) {
        CameraC c = cameraComponentRef.getComponent();
        c.isOrtho[cameraComponentRef.getIndex()] = ortho;

        Window window = ctx.getEngine().getWindow();
//        onWindowResize(new WindowResizeEvent(window, window.getWidth(), window.getHeight()));
        onFramebufferResized(new WindowEvents.FramebufferResizedEvent(window, window.getFbWidth(), window.getFbHeight(),
                window.getFbWidth(), window.getFbHeight()));
    }

    public boolean isOrtho() {
        CameraC c = cameraComponentRef.getComponent();
        return c.isOrtho[cameraComponentRef.getIndex()];
    }
}
