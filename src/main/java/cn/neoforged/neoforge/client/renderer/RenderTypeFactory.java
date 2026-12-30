package cn.neoforged.neoforge.client.renderer;

// (DeepSeek) 26.4: RenderType.create 是 package-private，Quark 需要自定义 RenderType（如 GlintRenderTypes），借此公共工厂创建。
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class RenderTypeFactory {
	private RenderTypeFactory() {
	}

	public static RenderType create(final String name, final RenderSetup setup) {
		return RenderType.create(name, setup);
	}
}
