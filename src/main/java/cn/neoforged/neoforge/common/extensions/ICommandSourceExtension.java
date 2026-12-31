package cn.neoforged.neoforge.common.extensions;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import net.minecraft.commands.CommandSource;

/// Additional methods for [CommandSource].
public interface ICommandSourceExtension {
    /// {@return the game profile of this command source, if available}
    default Optional<GameProfile> getGameProfile() {
        return Optional.empty();
    }
}
