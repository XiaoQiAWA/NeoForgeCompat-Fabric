package cn.neoforged.neoforge.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.ItemRenderPipelineVariant;
import net.minecraft.resources.Identifier;
import cn.neoforged.api.distmarker.Dist;
import cn.neoforged.bus.api.SubscribeEvent;
import cn.neoforged.fml.common.EventBusSubscriber;
import cn.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import cn.neoforged.neoforge.common.NeoForgeMod;

/**
 * NeoForge 兼容层：渲染管线。
 *
 * <p>与 NeoForge 26.4 原版对齐：自带 neoforge:core/item_unlit 顶点着色器，
 * 通过 finishDynamicPipeline（access widener 已放宽）构建无光照物品管线。</p>
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = NeoForgeMod.MOD_ID)
public final class NeoForgeRenderPipelines {
    /// 与 [RenderPipelines#item(RenderPipelines.ItemParameters)] 重复，但禁用方向着色与光照
    public static RenderPipeline itemUnlit(RenderPipelines.ItemParameters params) {
        return RenderPipelines.dynamicPipeline(
                params,
                "neoforge:item_unlit",
                parameters -> {
                    RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withVertexShader(Identifier.parse("neoforge:core/item_unlit"))
                            .withFragmentShader("core/item")
                            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS);
                    switch (parameters.variant().glintType()) {
                        case NORMAL -> builder.withSnippet(RenderPipelines.GLINT_SNIPPET);
                        case SPECIAL -> builder.withSnippet(RenderPipelines.GLINT_SNIPPET)
                                .withShaderDefine("GLINT_SPECIAL")
                                .withVertexBinding(0, DefaultVertexFormat.ENTITY_GLINT_SPECIAL);
                    }
                    // 兼容层：原版 finishDynamicPipeline 的 baseName 是 Identifier 补丁重载，
                    // 这里用 String 版并保留 neoforge/ 路径前缀，postfix 用变体名避免 location 冲突
                    return RenderPipelines.finishDynamicPipeline(
                            builder,
                            "neoforge/item_unlit",
                            parameters.variant().supportsOit(),
                            parameters.oitStage(),
                            nonOitBuilder -> nonOitBuilder
                                    .withColorTargetState(parameters.variant().nonOitColorTargetState())
                                    .withDepthStencilState(DepthStencilState.DEFAULT),
                            null,
                            null,
                            colorOutputBuilder -> colorOutputBuilder
                                    .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                                    .withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                            parameters.variant().name());
                });
    }

    /// 与 [EntityRenderPipelineVariant#TRANSLUCENT] 重复，但禁用方向着色与光照
    public static final EntityRenderPipelineVariant ENTITY_UNLIT_VARIANT = new EntityRenderPipelineVariant(
            "neoforge_translucent_unlit",
            new ColorTargetState(BlendFunction.TRANSLUCENT),
            DepthStencilState.DEFAULT,
            EntityRenderPipelineVariant.Lighting.NONE,
            true,
            true,
            true,
            false,
            false,
            false,
            false,
            false,
            false);

    @SubscribeEvent
    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerDynamicPipelines((registrar, _) -> {
            for (ItemRenderPipelineVariant variant : ItemRenderPipelineVariant.values()) {
                registrar.registerVariant(variant, stage -> itemUnlit(new RenderPipelines.ItemParameters(variant, stage)));
            }

            registrar.registerVariant(ENTITY_UNLIT_VARIANT, stage -> RenderPipelines.entity(new RenderPipelines.EntityParameters(ENTITY_UNLIT_VARIANT, stage)));
        });
    }

    private NeoForgeRenderPipelines() {}
}
