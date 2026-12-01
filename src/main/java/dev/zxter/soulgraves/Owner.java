package dev.zxter.soulgraves;

import net.minecraft.core.entity.player.Player;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public final class Owner {
    private static final UUID UNKNOWN = new UUID(0, 0);
    public static UUID of(Player player) {
        if (player.uuid != null && !UNKNOWN.equals(player.uuid)) return player.uuid;
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + player.username.toLowerCase(Locale.ROOT))
                .getBytes(StandardCharsets.UTF_8));
    }
}
