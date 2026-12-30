package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.WritableRegistry;
import cn.neoforged.neoforge.client.particle.ParticleProviderHelper;

/**
 * NeoForge 兼容层：粒子提供器注册事件。
 *
 * <p>26.4 把粒子提供器移到了客户端注册表 {@code BuiltInClientRegistries.PARTICLE_PROVIDER}，
 * 该注册表在客户端初始化完成、资源重载前冻结。模组必须在此阶段把每个粒子类型对应的
 * 提供器写入注册表，否则客户端启动/资源重载时会因找不到提供器而崩溃。</p>
 *
 * <p>事件在 {@link cn.neoforged.neoforge.compat.CompatClientInitializer#onClientSetup()} 中
 * 于客户端注册表冻结前广播，监听器可安全调用 {@link #register} / {@link #registerSpriteSet}。</p>
 */
public final class RegisterParticleProvidersEvent extends Event {

  private RegisterParticleProvidersEvent() {
  }

  /**
   * 直接注册一个粒子提供器（不需要贴图，或自行管理贴图）。
   */
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static <T extends ParticleOptions> void register(ParticleType<T> type, ParticleProvider<T> provider) {
    WritableRegistry<ParticleProvider<?>> registry = (WritableRegistry) (Object) BuiltInClientRegistries.PARTICLE_PROVIDER;
    registry.register(ParticleResources.particleTypeKey(type), provider, RegistrationInfo.BUILT_IN);
  }

  /**
   * 为需要贴图的粒子创建并注册提供器，同时把贴图集登记到等待重载绑定的列表中。
   */
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type,
                                                                  ParticleProviderHelper.SpriteRegistration<T> registration) {
    ParticleProvider<T> provider = ParticleProviderHelper.spriteRegistration(type, registration);
    WritableRegistry<ParticleProvider<?>> registry = (WritableRegistry) (Object) BuiltInClientRegistries.PARTICLE_PROVIDER;
    registry.register(ParticleResources.particleTypeKey(type), provider, RegistrationInfo.BUILT_IN);
  }

  /** 供兼容层内部在 {@code onClientSetup} 中广播时实例化。 */
  public static RegisterParticleProvidersEvent create() {
    return new RegisterParticleProvidersEvent();
  }
}
