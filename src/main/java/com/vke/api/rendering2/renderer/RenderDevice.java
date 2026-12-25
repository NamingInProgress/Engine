package com.vke.api.rendering2.renderer;

import com.vke.api.rendering2.renderer.buffer.GpuBuffer;
import com.vke.api.rendering.abstraction.renderer.data.ImmediateSubmit;
import com.vke.api.rendering2.renderer.commands.CommandBuffer;
import com.vke.api.rendering2.renderer.shader.Shader;
import com.vke.api.rendering2.renderer.shader.ShaderType;
import com.vke.api.rendering2.renderer.sync.Fence;
import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.textures.Sampler;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.core.FileIdentifier;
import com.vke.utils.io.Disposable;

import java.nio.ByteBuffer;

public interface RenderDevice extends Disposable {

    String backendType();
    // DeviceCapabilities capabilities()

    /** Memory Alloc **/
    GpuBuffer createBuffer(GpuBuffer.Description desc);
    Texture createTexture(Texture.TextureDesc desc);
    Sampler createSampler(Sampler.SamplerDesc desc);
    Shader createShader(ShaderType type, FileIdentifier id);

    ByteBuffer allocateManaged(int size);
    ByteBuffer allocate(int size);

    void freeAllocation(ByteBuffer buf);

    RenderAllocator allocator();

    /** Submit Operations **/
    void submit(QueueType type, Fence fence, CommandBuffer[] cmds, Semaphore[] waitSemaphores, Semaphore[] signalSemaphores);
    ImmediateSubmit immediateSubmit(QueueType qt, boolean useSignalSemaphore, boolean useFence);
    void waitIdle();
    void queueWaitIdle(QueueType type);

    /** Overloads **/
    default ImmediateSubmit immediateSubmit() {
        return immediateSubmit(QueueType.Transfer);
    }
    default ImmediateSubmit immediateSubmit(QueueType qt) {
        return immediateSubmit(qt, false);
    }
    default ImmediateSubmit immediateSubmit(QueueType qt, boolean useSignalSemaphore) {
        return immediateSubmit(qt, useSignalSemaphore, true);
    }

    default GpuBuffer createBufferManaged(RenderAllocator alloc, GpuBuffer.Description desc) {
        return alloc.allocate(createBuffer(desc));
    }
    default Texture createTextureManaged(RenderAllocator alloc, Texture.TextureDesc desc) {
        return alloc.allocate(createTexture(desc));
    }
    default Sampler createSamplerManaged(RenderAllocator alloc, Sampler.SamplerDesc desc) {
        return alloc.allocate(createSampler(desc));
    }
    default Shader createShaderManaged(RenderAllocator alloc, ShaderType type, FileIdentifier id) {
        return alloc.allocate(createShader(type, id));
    }

    default GpuBuffer createBufferManaged(GpuBuffer.Description desc) {
        return createBufferManaged(allocator(), desc);
    }
    default Texture createTextureManaged(Texture.TextureDesc desc) {
        return createTextureManaged(allocator(), desc);
    }
    default Sampler createSamplerManaged(Sampler.SamplerDesc desc) {
        return createSamplerManaged(allocator(), desc);
    }
    default Shader createShaderManaged(ShaderType type, FileIdentifier id) {
        return createShaderManaged(allocator(), type, id);
    }

}
