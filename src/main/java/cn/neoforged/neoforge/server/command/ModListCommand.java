package cn.neoforged.neoforge.server.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.Locale;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import cn.neoforged.fml.ModList;

/**
 * NeoForge 兼容层：/neoforge mods 命令。
 *
 * <p>NeoForge 原版通过 applyForEachModFile 遍历模组文件；
 * Fabric 兼容层改用 applyForEachModContainer 遍历模组容器。</p>
 */
class ModListCommand {
    static ArgumentBuilder<CommandSourceStack, ?> register() {
        return Commands.literal("mods")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL))
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> CommandUtils.makeTranslatableWithFallback("commands.neoforge.mods.list",
                            ModList.get().applyForEachModContainer(container -> {
                                var info = container.getModInfo();
                                return String.format(Locale.ROOT, "%s : %s (%s)",
                                        container.getModId(),
                                        info.getDisplayName(),
                                        info.getVersion());
                            }).stream().collect(Collectors.joining("\n- ", "\n- ", ""))),
                            false);
                    return 0;
                });
    }
}
