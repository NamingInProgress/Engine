package com.vke.core.game.scene;

import com.carrotsearch.hppc.IntArrayList;
import com.vke.api.rendering.vulkan.buffer.CpuBuffer;
import com.vke.core.Context;
import com.vke.core.ecs.backend.Archetype;
import com.vke.core.ecs.services.EcsManager;
import com.vke.core.game.object.GameObject;
import com.vke.impl.ecs.LocalTransformC;
import com.vke.impl.ecs.TransformC;
import com.vke.impl.ecs.WorldTransformC;
import org.joml.Matrix4f;

import java.util.Arrays;
import java.util.List;

public class NodeHierarchy {
    public static final int INIITIAL_CAP = 1024;

    private CompiledTransformNode[] compiledNodes = new CompiledTransformNode[INIITIAL_CAP];
    private int nodeLength;
    private int nodeCapacity = INIITIAL_CAP;

    private boolean hierarchyDirty = true;

    private final Context context;
    private final EcsManager ecs;

    private final SceneGraph sceneGraph;

    private GameObject[] entityToGameObject;

    public NodeHierarchy(Context context, EcsManager ecs) {
        this.context = context;
//        EcsManager actual = ecs.assumeImplementation();
//        if (!(actual instanceof EcsManagerImpl)) {
//            context.getLogger().warn("3rd Party ECS detected! Make sure that your entity-ids start at 0 and are contiguous!");
//        }

        this.ecs = ecs;

        this.sceneGraph = new SceneGraph(INIITIAL_CAP);
        this.entityToGameObject = new GameObject[INIITIAL_CAP];
    }

    private void growNodes(int min) {
        if (nodeCapacity < min) {
            double cap = nodeCapacity;
            while (cap < min) {
                cap *= CpuBuffer.GROWTH_FAC;
            }
            nodeCapacity = (int) Math.ceil(cap);
            compiledNodes = Arrays.copyOf(compiledNodes, nodeCapacity);
        }
    }

    private CompiledTransformNode getOrCreateNode(int index) {
        growNodes(index + 1);
        if (compiledNodes[index] == null) {
            compiledNodes[index] = new CompiledTransformNode();
        }
        return compiledNodes[index];
    }

    public void markDirty() {
        this.hierarchyDirty = true;
    }

    public void updateTransforms() {
        if (hierarchyDirty) {
            buildWholeHierarchy();
            hierarchyDirty = false;
        }
        evaluateTransforms();
    }

    public void buildWholeHierarchy() {
        nodeLength = 0;

        // Pass 1: Iterate roots in SceneGraph directly (Skip ECS query overhead for roots)
        int rootEntity = sceneGraph.iterChildren(-1);
        while (rootEntity != -1) {

            nodeLength = dfs(rootEntity, -1, nodeLength);
            rootEntity = sceneGraph.nextChild(rootEntity);
        }
    }

    private int dfs(int entity, int parentNodeIdx, int currentWriteIdx) {
        @SuppressWarnings("appearently you can write anything in here and intellij will shut up lmao")
        int nodeIdx = currentWriteIdx;

        EcsManager.EntityLocation location = ecs.locateEntity(entity);
        Archetype at = location.archetype();
        TransformC tc = at.getComponentById(TransformC.ID);
        LocalTransformC ltc = at.getComponentById(LocalTransformC.ID);
        WorldTransformC wtc = at.getComponentById(WorldTransformC.ID);

        growNodes(nodeIdx + 1);
        CompiledTransformNode node = buildCompiledNode(nodeIdx, parentNodeIdx, location.index(), tc, ltc, wtc);

        int nextWriteIdx = nodeIdx + 1;

        int child = sceneGraph.iterChildren(entity);
        while (child != -1) {
            nextWriteIdx = dfs(child, nodeIdx, nextWriteIdx);
            child = sceneGraph.nextChild(child);
        }

        node.subSize = (nextWriteIdx - 1) - nodeIdx;
        return nextWriteIdx;
    }

    private CompiledTransformNode buildCompiledNode(int nodeIdx, int parentNodeIdx, int cindex, TransformC tc, LocalTransformC ltc, WorldTransformC wtc) {
        CompiledTransformNode cn = getOrCreateNode(nodeIdx);
        cn.dirty = tc.dirty;
        cn.dirty[cindex] = true;
        cn.x = tc.x;
        cn.y = tc.y;
        cn.z = tc.z;

        cn.ox = tc.ox;
        cn.oy = tc.oy;
        cn.oz = tc.oz;

        cn.sx = tc.sx;
        cn.sy = tc.sy;
        cn.sz = tc.sz;

        cn.rx = tc.rx;
        cn.ry = tc.ry;
        cn.rz = tc.rz;
        cn.rw = tc.rw;

        cn.ldirty = ltc.dirty;
        cn.ldirty[cindex] = true;
        cn.lx = ltc.x;
        cn.ly = ltc.y;
        cn.lz = ltc.z;

        cn.lox = ltc.ox;
        cn.loy = ltc.oy;
        cn.loz = ltc.oz;

        cn.lsx = ltc.sx;
        cn.lsy = ltc.sy;
        cn.lsz = ltc.sz;

        cn.lrx = ltc.rx;
        cn.lry = ltc.ry;
        cn.lrz = ltc.rz;
        cn.lrw = ltc.rw;

        cn.cindex = cindex;

        cn.worldMatrix = wtc.worldMatrix;
        cn.hierarchyMatrix = wtc.hierarchyMatrix;
        cn.worldMatIndex = cindex * 16;

        cn.parentNode = parentNodeIdx;
        return cn;
    }

    private void evaluateTransforms() {
        Matrix4f transformM = new Matrix4f();
        Matrix4f localM = new Matrix4f();
        Matrix4f parentHierarchyM = new Matrix4f();
        Matrix4f currentHierarchyM = new Matrix4f();
        Matrix4f resultM = new Matrix4f();

        int pendingHierarchyDirty = 0;

        for (int i = 0; i < nodeLength; i++) {
            CompiledTransformNode node = compiledNodes[i];
            if (node == null) {
                continue;
            }

            int idx = node.cindex;
            boolean tDirty = node.dirty[idx];
            boolean lDirty = node.ldirty[idx];
            boolean hierarchyPropagated = pendingHierarchyDirty > 0;

            if (hierarchyPropagated) {
                pendingHierarchyDirty--;
            }

            boolean needsHierarchyUpdate = tDirty || hierarchyPropagated;
            boolean needsWorldUpdate = needsHierarchyUpdate || lDirty;

            if (needsWorldUpdate) {
                if (needsHierarchyUpdate) {
                    transformM.translationRotateScale(
                            node.x[idx], node.y[idx], node.z[idx],
                            node.rx[idx], node.ry[idx], node.rz[idx], node.rw[idx],
                            node.sx[idx], node.sy[idx], node.sz[idx]
                    );

                    if (node.parentNode == -1) {
                        currentHierarchyM.set(transformM);
                    } else {
                        CompiledTransformNode parent = compiledNodes[node.parentNode];
                        parentHierarchyM.set(parent.hierarchyMatrix, parent.worldMatIndex);
                        parentHierarchyM.mul(transformM, currentHierarchyM);
                    }

                    if (node.hierarchyMatrix != null) {
                        currentHierarchyM.get(node.hierarchyMatrix, node.worldMatIndex);
                    }

                    if (node.subSize > pendingHierarchyDirty) {
                        pendingHierarchyDirty = node.subSize;
                    }
                } else {
                    currentHierarchyM.set(node.hierarchyMatrix, node.worldMatIndex);
                }

                localM.translationRotateScale(
                        node.lx[idx], node.ly[idx], node.lz[idx],
                        node.lrx[idx], node.lry[idx], node.lrz[idx], node.lrw[idx],
                        node.lsx[idx], node.lsy[idx], node.lsz[idx]
                );

                currentHierarchyM.mul(localM, resultM);
                resultM.get(node.worldMatrix, node.worldMatIndex);

                node.dirty[idx] = false;
                node.ldirty[idx] = false;
            }
        }
    }

    public void addChild(int parentId, int childId) {
        sceneGraph.attachToParent(childId, parentId);
        markDirty();
    }

    public void getChildren(int parentId, List<GameObject> dest) {
        int child = sceneGraph.iterChildren(parentId);
        while (child != -1) {
            GameObject obj = entityToGameObject[child];
            dest.add(obj);
            child = sceneGraph.nextChild(child);
        }
    }

    public GameObject upcast(int entity) {
        return entityToGameObject[entity];
    }

    public GameObject getParent(int entity) {
        int parentId = sceneGraph.parentOf(entity);
        return entityToGameObject[parentId];
    }

    public void spawned(int entityId, GameObject obj) {
        if (entityToGameObject.length <= entityId) {
            entityToGameObject = Arrays.copyOf(entityToGameObject, entityId);
        }
        entityToGameObject[entityId] = obj;
        sceneGraph.attachToParent(entityId, -1);
        markDirty();
    }

    public void deleted(int entityId) {
        entityToGameObject[entityId] = null;

        IntArrayList deletedIds = new IntArrayList();
        sceneGraph.deleteNode(entityId, deletedIds);
        markDirty();

        for (int i = 0; i < deletedIds.elementsCount; i++) {
            int delEnt = deletedIds.buffer[i];
            entityToGameObject[delEnt] = null;
        }

        ecs.destroyEntities(deletedIds.buffer, 0, deletedIds.elementsCount);
    }
}
