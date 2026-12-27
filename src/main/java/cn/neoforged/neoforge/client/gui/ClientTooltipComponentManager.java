/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.client.gui;

import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.function.Function;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import cn.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Manager for {@link ClientTooltipComponent} factories.
 * <p>
 * Provides a lookup.
 */
public final class ClientTooltipComponentManager {
    private static ImmutableMap<Class<? extends TooltipComponent>, Function<TooltipComponent, ClientTooltipComponent>> FACTORIES;

    /**
     * Creates a client component for the given argument, or null if unsupported.
     */
    @Nullable
    public static ClientTooltipComponent createClientTooltipComponent(TooltipComponent component) {
        //  尚未初始化（资源重载前）时视为没有注册工厂
        if (FACTORIES == null) {
            return null;
        }
        var factory = FACTORIES.get(component.getClass());
        return factory != null ? factory.apply(component) : null;
    }

    @ApiStatus.Internal
    public static void init() {
        var factories = new HashMap<Class<? extends TooltipComponent>, Function<TooltipComponent, ClientTooltipComponent>>();
        var event = new RegisterClientTooltipComponentFactoriesEvent(factories);
        NeoForgeRegistrationBridge.post(event);
        FACTORIES = ImmutableMap.copyOf(factories);
    }

    private ClientTooltipComponentManager() {}
}
