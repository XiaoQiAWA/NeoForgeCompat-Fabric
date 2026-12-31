package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;

/**
 * NeoForge 兼容层：第一人称手臂渲染前触发，是 {@code RenderHandEvent} 的更精细版本，
 * 可用于替换手臂渲染（例如给手臂穿护甲）。
 *
 * <p>可取消：取消后手臂不渲染。</p>
 */
public class RenderArmEvent extends Event implements ICancellableEvent {
    private final PoseStack poseStack;
    private final SubmitNodeCollector submitNodeCollector;
    private final int lightCoords;
    private final Identifier skinTexture;
    private final boolean hasSleeve;
    private final PlayerRenderState playerRenderState;
    private final HumanoidArm arm;
    private final ModelPart armPart;

    public RenderArmEvent(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            Identifier skinTexture,
            boolean hasSleeve,
            PlayerRenderState playerRenderState,
            HumanoidArm arm,
            ModelPart armPart) {
        this.poseStack = poseStack;
        this.submitNodeCollector = submitNodeCollector;
        this.lightCoords = lightCoords;
        this.skinTexture = skinTexture;
        this.hasSleeve = hasSleeve;
        this.playerRenderState = playerRenderState;
        this.arm = arm;
        this.armPart = armPart;
    }

    /** {@return 正在渲染的手臂} */
    public HumanoidArm getArm() {
        return arm;
    }

    /** {@return 渲染使用的 pose stack} */
    public PoseStack getPoseStack() {
        return poseStack;
    }

    /** {@return submit node 收集器} */
    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    /** {@return 渲染使用的 packed 光照（天空+方块）} */
    public int getLightCoords() {
        return lightCoords;
    }

    /** {@return 皮肤纹理} */
    public Identifier getSkinTexture() {
        return skinTexture;
    }

    /** {@return 是否显示袖子} */
    public boolean hasSleeve() {
        return hasSleeve;
    }

    /** {@return 正在渲染的手臂模型部件} */
    public ModelPart getArmPart() {
        return armPart;
    }

    /** {@return 被渲染手臂的玩家渲染状态} */
    public PlayerRenderState getPlayerRenderState() {
        return playerRenderState;
    }
}
