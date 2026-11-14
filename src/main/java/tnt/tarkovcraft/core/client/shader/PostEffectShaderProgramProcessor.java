package tnt.tarkovcraft.core.client.shader;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;
import tnt.tarkovcraft.core.api.event.client.ClientCoreEventHooks;
import tnt.tarkovcraft.core.api.shader.PostEffectShaderProgram;

import java.util.*;

public final class PostEffectShaderProgramProcessor {

    public static final PostEffectShaderProgramProcessor INSTANCE = new PostEffectShaderProgramProcessor();

    private final List<PostEffectShaderProgram> registeredPrograms = new ArrayList<>();
    private final Set<Identifier> dynamicPipelines = new HashSet<>();
    private final Map<Identifier, PostChain> appliedPostEffects = new HashMap<>();
    private GpuBufferSlice activeDynamicUniformBuffer;

    private PostEffectShaderProgramProcessor() {
    }

    public void init(boolean allowCosmeticShaders) {
        var registryResult = ClientCoreEventHooks.onPostChainShaderRegister(allowCosmeticShaders);
        synchronized (INSTANCE) {
            this.registeredPrograms.addAll(registryResult);
            for (PostEffectShaderProgram program : this.registeredPrograms) {
                program.applyDynamicUniforms(this.dynamicPipelines::add);
            }
        }
    }

    public void tick() {
        Minecraft client = Minecraft.getInstance();
        Entity camera = client.getCameraEntity();
        if (camera == null || !camera.isAlive() || !(camera instanceof LivingEntity entity)) {
            return;
        }
        this.registeredPrograms.forEach(program -> program.tickProgram(client, entity));
    }

    public void render(Minecraft client, CrossFrameResourcePool resourcePool) {
        DeltaTracker deltaTracker = client.getDeltaTracker();
        for (PostEffectShaderProgram program : this.registeredPrograms) {
            if (program.active()) {
                this.processSingleShader(program, client, resourcePool, deltaTracker);
            } else if (!this.appliedPostEffects.isEmpty()) {
                Identifier programId = program.postChainId();
                PostChain postChain = this.appliedPostEffects.get(programId);
                if (postChain != null) {
                    postChain.closePersistentTargets();
                    this.appliedPostEffects.remove(programId);
                }
            }
        }
    }

    public RenderPipeline modifyDynamicPipeline(RenderPipeline pipeline) {
        Identifier pipelineId = pipeline.getLocation();
        if (this.dynamicPipelines.contains(pipelineId)) {
            RenderPipeline.Builder builder = pipeline.toBuilder();
            return builder.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .build();
        }
        return pipeline;
    }

    public @Nullable GpuBufferSlice getActiveDynamicUniformBuffer() {
        return this.activeDynamicUniformBuffer;
    }

    public void resetShaders() {
        this.registeredPrograms.forEach(PostEffectShaderProgram::resetShader);
    }

    private void processSingleShader(PostEffectShaderProgram program, Minecraft client, CrossFrameResourcePool resourcePool, DeltaTracker deltaTracker) {
        Identifier postChainId = program.postChainId();
        PostChain postChain = client.getShaderManager().getPostChain(postChainId, LevelTargetBundle.MAIN_TARGETS);
        if (postChain != null) {
            program.onRender(deltaTracker);
            this.activeDynamicUniformBuffer = program.getDynamicUniformBuffer();
            GameRenderer gameRenderer = client.gameRenderer;
            postChain.process(gameRenderer.mainRenderTarget(), resourcePool);
            this.appliedPostEffects.put(postChainId, postChain);
        }
        this.activeDynamicUniformBuffer = null;
    }
}
