/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.client.event;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.ItemLike;
import cn.neoforged.neoforge.client.color.item.ItemColor;
import cn.neoforged.neoforge.client.color.item.ItemColors;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import cn.neoforged.fml.LogicalSide;
import cn.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Fired for registering block and item color handlers at the appropriate time.
 * See the two subclasses for registering block or item color handlers.
 *
 * <p>These events are fired on the mod-specific event bus, only on the {@linkplain LogicalSide#CLIENT logical client}.</p>
 *
 * @see BlockTintSources
 * @see RegisterColorHandlersEvent.ColorResolvers
 */
public abstract class RegisterColorHandlersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    protected RegisterColorHandlersEvent() {}

    /**
     * Fired for registering block color handlers.
     *
     * <p>This event is not {@linkplain ICancellableEvent cancellable}.</p>
     *
     * <p>This event is fired on the mod-specific event bus, only on the {@linkplain LogicalSide#CLIENT logical client}.</p>
     */
    public static class BlockTintSources extends RegisterColorHandlersEvent {
        private final BlockColors blockColors;

        @ApiStatus.Internal
        public BlockTintSources(BlockColors blockColors) {
            this.blockColors = blockColors;
        }

        /**
         * {@return the block colors registry}
         *
         * @see BlockColors#register(List, net.minecraft.world.level.block.Block...)
         */
        public BlockColors getBlockColors() {
            return blockColors;
        }

        /**
         * Registers a list of {@link BlockTintSource}s for a set of blocks.
         *
         * @param tintSources The color provider
         * @param blocks      The blocks
         */
        public void register(List<BlockTintSource> tintSources, net.minecraft.world.level.block.Block... blocks) {
            blockColors.register(tintSources, blocks);
        }
    }

    /**
     * 兼容旧版物品染色注册事件。
     *
     * <p>原版 26.4 已移除 {@code ItemColors}，物品染色改为模型 JSON 的 {@code tints} 字段。
     * 兼容层保留这个事件，把注册结果交给 {@link ItemColors}，在烘焙后的物品模型生成渲染状态时应用。</p>
     */
    public static class Item extends RegisterColorHandlersEvent {
        private final ItemColors itemColors;

        @ApiStatus.Internal
        public Item(ItemColors itemColors) {
            this.itemColors = itemColors;
        }

        /** {@return 物品染色注册表} */
        public ItemColors getItemColors() {
            return itemColors;
        }

        /** 为若干物品注册旧式 {@link ItemColor}。 */
        public void register(ItemColor color, ItemLike... items) {
            itemColors.register(color, items);
        }
    }

    /**
     * Allows registration of custom {@link ColorResolver} implementations to be used with
     * {@link net.minecraft.client.renderer.block.BlockAndTintGetter#getBlockTint(BlockPos, ColorResolver)}.
     */
    public static class ColorResolvers extends RegisterColorHandlersEvent {
        private final ImmutableList.Builder<ColorResolver> builder;

        @ApiStatus.Internal
        public ColorResolvers(ImmutableList.Builder<ColorResolver> builder) {
            this.builder = builder;
        }

        public void register(ColorResolver resolver) {
            this.builder.add(resolver);
        }
    }
}
