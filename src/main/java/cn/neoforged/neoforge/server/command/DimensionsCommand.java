package cn.neoforged.neoforge.server.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

class DimensionsCommand {
    static ArgumentBuilder<CommandSourceStack, ?> register() {
        return Commands.literal("dimensions")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL)) //permission
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> CommandUtils.makeTranslatableWithFallback("commands.neoforge.dimensions.list"), true);

                    Map<Identifier, List<Component>> types = new HashMap<>();
                    for (ServerLevel dim : ctx.getSource().getServer().getAllLevels()) {
                        // 兼容层：DimensionType 无 key()；用维度自身的 key
                        types.computeIfAbsent(dim.dimension().identifier(), k -> new ArrayList<>()).add(Component.literal(dim.dimension().identifier().toString()));
                    }

                    types.keySet().stream().sorted().forEach(key -> {
                        ctx.getSource().sendSuccess(() -> {
                            var component = Component.literal(key + ": ");
                            var components = types.get(key);

                            for (int i = 0; i < components.size(); i++) {
                                component.append(components.get(i));

                                if (i + 1 < components.size())
                                    component.append(", ");
                            }

                            return component;
                        }, false);
                    });
                    return 0;
                });
    }
}
