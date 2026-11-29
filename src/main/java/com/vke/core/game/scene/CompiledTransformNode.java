package com.vke.core.game.scene;

public class CompiledTransformNode {
    public int worldMatIndex;
    public float[] worldMatrix;
    public float[] hierarchyMatrix;

    public int cindex;
    public float[] x, y, z;
    public float[] ox, oy, oz;
    public float[] rx, ry, rz, rw;
    public float[] sx, sy, sz;
    public boolean[] dirty;

    public float[] lx, ly, lz;
    public float[] lox, loy, loz;
    public float[] lrx, lry, lrz, lrw;
    public float[] lsx, lsy, lsz;
    public boolean[] ldirty;

    public int parentNode;
    public int subSize;
}
