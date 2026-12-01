package com.vke.core.game.object;

import com.vke.core.Context;
import com.vke.core.ecs.CRef;
import com.vke.core.ecs.component.Component;
import com.vke.core.ecs.component.mask.ComponentMask;
import com.vke.core.ecs.services.EcsManager;
import com.vke.core.game.object.controller.GameObjectController;
import com.vke.core.game.scene.service.HierarchyManager;
import com.vke.core.game.scene.NodeHierarchy;
import com.vke.core.services2.Services;
import com.vke.impl.ecs.LocalTransformC;
import com.vke.impl.ecs.TransformC;
import com.vke.impl.ecs.WorldTransformC;
import com.vke.utils.StringUtils;
import com.vke.utils.Utils;

import java.util.Arrays;
import java.util.HashSet;

public abstract class AbstractGameObject implements GameObject {
    public static final int[] TRANSFORM_IDS = {TransformC.ID, LocalTransformC.ID, WorldTransformC.ID};

    protected final Context ctx;
    protected final EcsManager ecs;

    private final HashSet<CRef<?>> activeRefs;

    protected int entityId;
    private ComponentMask mask;

    private final GameObjectTransform transform;
    private final GameObjectTransform localTransform;
    private final NodeHierarchy hierarchy;

    public AbstractGameObject(Context ctx) {
        this.ctx = ctx;
        HierarchyManager gom = ctx.service(Services.HIERARCHY);
        this.hierarchy = gom.getHierarchy();
        this.ecs = ctx.service(Services.ECS);
        this.entityId = -1;

        this.activeRefs = new HashSet<>();
        this.mask = createMask();

        this.transform = new GameObjectTransform(this, TransformC.ID, hierarchy);
        this.localTransform = new GameObjectTransform(this, LocalTransformC.ID, hierarchy);
    }

    protected abstract ComponentMask createMask();

    @Override
    public Context getContext() {
        return ctx;
    }

    @Override
    public int entityId() {
        return entityId;
    }

    protected void requireSpawned() {
        if (!isSpawned()) {
            EcsManager ecs = getContext().service(Services.ECS);
            int[] componentIds = components().getComponents();
            String[] componentNames = new String[componentIds.length];
            for (int i = 0; i < componentIds.length; i++) {
                componentNames[i] = ecs.getComponentName(componentIds[i]);
            }
            String components = StringUtils.joinNiceLanguage(componentNames, true);
            throw new IllegalStateException("This GameObject hsa not been spawned in yet! This GameObject has the components " + components);
        }
    }

    private void setupComponents() {
        //initialize the component
        getTransform().transformComponent();
        getLocalTransform().transformComponent();
    }

    @Override
    public void spawn() {
        if (this.entityId != -1) throw new IllegalStateException("Cannot spawn 2 entities from the same game object.");
        this.entityId = ecs.spawnEntities(1, mask, (at, left, right, eidx, eid) -> {
            int idx = left + eidx;
            for (int component : mask.getComponents()) {
                Component c = at.getComponentById(component);
                c.initialize(idx);
            }
        })[0];

        setupComponents();

        hierarchy.addChild(-1, entityId);
        hierarchy.spawned(entityId, this);

        onSpawned();
    }

    @Override
    public GameObjectTransform getTransform() {
        return transform;
    }

    @Override
    public GameObjectTransform getLocalTransform() {
        return localTransform;
    }

    @Override
    public void setComponents(ComponentMask mask) {
        this.mask = mask;
    }

    private GameObject _createFromSpawnedEntity(int entity) {
        GameObject go = createFromSpawnedEntity(entity);
        go.setComponents(this.components().copy());
        if (go instanceof AbstractGameObject ago) {
            ago.entityId = entity;
        }
        return go;
    }

    protected abstract GameObject createFromSpawnedEntity(int entity);

    @SafeVarargs
    @Override
    @SuppressWarnings("unchecked")
    public final <G extends GameObject> G[] spawnBatch(int num, G... ignore) {
        G[] array = Arrays.copyOf(ignore, num);
        int[] comps = mask.getComponents();
        int numC = comps.length;
        
        /*
        ESSAY
        So the component mask has sorted ids inside of it, that means that the archetypes internal component storage
        MUST have the same natural ordering of components as we do. that means, that we can cache the reference components
        and indices beforehand here in these small helper arrays. the archetypes are immutable, that means their mask wont change.
        thereforere the below optimization hack is actually safe and working.
        ESSAY END
         */
        
        Component[] references = new Component[numC];
        int[] indices = new int[numC];
        for (int i = 0; i < numC; i++) {
            var ref = getComponent(comps[i]);
            references[i] = ref.getComponent();
            indices[i] = ref.getIndex();
        }

        ecs.spawnEntities(num, mask, (at, left, right, entityIndex, entityId) -> {
            Component[] components = at.getComponents();
            for (int i = 0, componentsLength = components.length; i < componentsLength; i++) {
                Component c = components[i];
                c.copyFrom(references[i], left + entityIndex, indices[i]);
            }
            GameObject obj = _createFromSpawnedEntity(entityId);
            //init transform as well
            if (obj instanceof AbstractGameObject ago) {
                ago.setupComponents();
            }

            obj.onSpawned();
            hierarchy.addChild(-1, entityId);
            hierarchy.spawned(entityId, obj);
            array[entityIndex] = (G) obj;
        });
        return array;
    }

    @Override
    public <G extends GameObject> G duplicate() {
        return this.<G>spawnBatch(1)[0];
    }

    @Override
    public void destroy() {
        if (entityId == -1) throw new IllegalStateException("Cannot spawn 2 entities from the same game object.");
        for (var r : activeRefs) {
            r.drop();
        }
        activeRefs.clear();
        hierarchy.deleted(entityId);
        this.entityId = -1;
    }

    @Override
    public void addComponents(int... componentIds) {
        setComponentMask(mask.addComponents(componentIds));
    }

    @Override
    public void removeComponents(int... componentIds) {
        setComponentMask(mask.removeComponents(componentIds));
    }

    public void setComponentMask(ComponentMask newMask) {
        requireSpawned();
        this.mask = newMask;

        if (this instanceof RestrictedGameObject rgo) {
            int culprit;
            if ((culprit = Utils.intsNotContainAnyIntThenReturnInt(mask.getComponents(), rgo.getFixedComponents())) != -1) {
                String compName = ecs.getComponentName(culprit);
                throw new UnsupportedOperationException(String.format("Cannot remove component %s from %s!", compName, getClass().getSimpleName()));
            }
        }

        int culprit;
        if ((culprit = Utils.intsNotContainAnyIntThenReturnInt(mask.getComponents(), TRANSFORM_IDS)) != -1) {
            String compName = ecs.getComponentName(culprit);
            throw new UnsupportedOperationException(String.format("Cannot remove component %s from %s!", compName, getClass().getSimpleName()));
        }

        ecs.transitionEntity(entityId, mask, null);
    }

    @Override
    public <T extends Component> CRef<T> getComponent(int id) {
        CRef<T> r = ecs.obtainComponentReference(entityId, id);
        this.activeRefs.add(r);
        return r;
    }

    @Override
    public ComponentMask components() {
        return this.mask;
    }

    @Override
    public void control(GameObjectController controller) {
        controller.setAttachedObject(this);
    }
}
