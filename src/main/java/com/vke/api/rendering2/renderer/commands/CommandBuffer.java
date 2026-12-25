package com.vke.api.rendering2.renderer.commands;

import com.vke.api.assets.AssetHandle;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.api.rendering2.renderer.buffer.GpuBuffer;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.utils.io.Disposable;

public interface CommandBuffer extends Disposable {

    boolean isRecording();
    boolean isRendering();

    void begin();
    void end();

    void beginRendering(/*RenderingInfo info*/); // TODO: Implement
    void endRendering();

    void reset();

    void bindPipeline(AssetHandle<Pipeline> pipeline);
    void setPushConstants(AssetHandle<Pipeline> pipeline);
    void bindDescriptorSets(AssetHandle<Pipeline> pipeline);

    void setScissor(int x, int y, int width, int height);
    void setViewport(float x, float y, float width, float height, float minDepth, float maxDepth);

    void draw(int vertexCount, int instanceCount, int firstVertex, int firstInstance);
    void drawIndexed(int indexCount, int instanceCount, int firstIndex, int vertexOffset, int firstInstance);

    void bindVBO(GpuBuffer vbo);
    void bindIBO(GpuBuffer ibo);

    // TODO: Verify correct params
//    void copyBufferToImage(GpuBuffer buffer, Texture image, int mip, int layer);
//    void copyImageToBuffer(GpuBuffer buffer, Texture image, int mip, int layer);
//    void copyImageToImage(Texture src, Texture dst, int srcMip, int srcLayer, int dstMip, int dstLayer);

    default void setViewport(int x, int y, int width, int height) {
        setViewport(x, y, width, height, 0, 1);
    }
}
