package dev.zxter.soulgraves;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.net.entity.NetEntityHandler;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class SoulGraves implements ModInitializer {
    static Path data;
    public static int decorBlockId = 3921;
    public void onInitialize() {
        var loader = FabricLoader.getInstance();
        data = loader.getGameDir().resolve("soulgraves-data");
        Path config = loader.getConfigDir().resolve("soulgraves.properties");
        Properties properties = new Properties();
        try {
            Files.createDirectories(config.getParent());
            if (Files.notExists(config)) Files.writeString(config, "# Same network ID on clients and server\nentityNetworkId=29851\ndecorBlockId=3921\n");
            try (Reader in = Files.newBufferedReader(config)) { properties.load(in); }
        } catch (IOException e) { throw new UncheckedIOException(e); }
        decorBlockId = Integer.parseInt(properties.getProperty("decorBlockId", "3921").trim());
        net.minecraft.core.data.registry.Registries.NAMESPACES.register("soulgraves", "soulgraves");
        int id = Integer.parseInt(properties.getProperty("entityNetworkId", "29851").trim());
        if (id < 1 || id > Short.MAX_VALUE || NetEntityHandler.hasType(id))
            throw new IllegalStateException("Invalid or occupied soulgraves entityNetworkId: " + id);
        net.minecraft.core.entity.EntityDispatcher.getInstance().addMapping(GraveEntity.class,
                net.minecraft.core.util.collection.NamespaceID.getPermanent("soulgraves", "grave"), w -> new GraveEntity(w, 0, 0, 0));
        NetEntityHandler.registerNetworkEntry(new GraveNetwork(), id);
    }
}
