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
import cn.neoforged.api.distmarker.Dist;
import cn.neoforged.bus.api.SubscribeEvent;
import cn.neoforged.fml.common.EventBusSubscriber;
import cn.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import cn.neoforged.neoforge.common.NeoForgeMod;

/**
 * NeoForge 兼容层：渲染管线。
 *
 * <p>NeoForge 原版通过私有 finishDynamicPipeline 构建无光照物品管线；
 * 原版 26.4 该方法是私有的，兼容层改用公开 dynamicPipeline API。</p>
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
                            // 兼容层：原版 26.4 无 neoforge:core/item_unlit 着色器；用原版 core/item
                            .withVertexShader("core/item")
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
                    // 兼容层：Builder.build() 要求先设置 location（原版 finishDynamicPipeline 内部设置）
                    builder.withLocation("pipeline/neoforge/item_unlit");
                    return builder.build();
                });
    }

    /// 与 [EntityRenderPipelineVariant#TRANSLUCENT] 重复，但禁用方向着色与光照
    public static final EntityRenderPipelineVariant ENTITY_UNLIT_VARIANT = new EntityRenderPipelineVariant(
            "neoforge_translucent_unlit",
            new ColorTargetState(BlendFunction.TRANSLUCENT),
            DepthStencilState.DEFAULT,
            EntityRenderPipelineVariant.Lighting.NONE,
            true,
            false,
            false,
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
