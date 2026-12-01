package dev.zxter.soulgraves;

import com.mojang.nbt.NbtIo;
import com.mojang.nbt.tags.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;

final class GraveStore {
    record ChunkKey(int dimension, int x, int z) {}
    record Record(List<Site> sites, UUID active, ListTag items, boolean issued) {}
    private final Path directory;
    private final Map<UUID, Record> owners = new HashMap<>();
    private final Map<ChunkKey, List<Site>> chunks = new HashMap<>();

    GraveStore(Path directory) throws IOException {
        this.directory = directory;
        if (Files.notExists(directory)) return;
        try (var files = Files.newDirectoryStream(directory, "*.nbt")) {
            for (Path file : files) {
                UUID owner = UUID.fromString(file.getFileName().toString().replace(".nbt", ""));
                try (var input = Files.newInputStream(file)) {
                    CompoundTag tag = NbtIo.readCompressed(input);
                    if (tag.getInteger("version") != 1) throw new IOException("Unknown grave format: " + file);
                    ListTag list = tag.getList("sites");
                    List<Site> sites = new ArrayList<>();
                    for (int i = 0; i < list.tagCount(); ++i) sites.add(Site.decode((CompoundTag)list.tagAt(i)));
                    UUID active = tag.containsKey("active") ? UUID.fromString(tag.getString("active")) : null;
                    owners.put(owner, new Record(List.copyOf(sites), active, tag.getList("items"), tag.getBooleanOrDefault("issued", false)));
                    sites.forEach(site -> index(owner, site));
                }
            }
        }
    }

    record Location(UUID owner, Site site) {}
    private final Map<UUID, Location> locations = new HashMap<>();

    private void index(UUID owner, Site site) {
        locations.put(site.id(), new Location(owner, site));
        chunks.computeIfAbsent(new ChunkKey(site.dimension(), site.x() >> 4, site.z() >> 4),
                key -> new ArrayList<>()).add(site);
    }
    List<Site> inChunk(int dimension, int x, int z) {
        return chunks.getOrDefault(new ChunkKey(dimension, x, z), List.of());
    }
    Record get(UUID owner) { return owners.get(owner); }
    Site active(UUID owner) {
        Record record = get(owner);
        if (record == null || record.active == null) return null;
        return record.sites.get(record.sites.size() - 1);
    }
    void death(UUID owner, Site site, ListTag items) throws IOException {
        Record old = get(owner);
        List<Site> sites = new ArrayList<>();
        if (old != null) sites.addAll(old.sites);
        sites.add(site);
        persist(owner, new Record(List.copyOf(sites), site.id(), items, false));
        index(owner, site);
    }
    void markIssued(UUID owner) throws IOException {
        Record old = get(owner);
        if (!old.issued) persist(owner, new Record(old.sites, old.active, old.items, true));
    }
    void clear(UUID owner, UUID grave) throws IOException {
        Record old = get(owner);
        if (old == null || !grave.equals(old.active)) throw new IllegalStateException("Inactive grave");
        remove(locations.get(grave));
    }
    Location locate(UUID id) { return locations.get(id); }

    void remove(Location location) throws IOException {
        Site site = location.site();
        Record old = get(location.owner());
        List<Site> remaining = new ArrayList<>(old.sites);
        remaining.remove(site);
        boolean active = site.id().equals(old.active);
        persist(location.owner(), new Record(List.copyOf(remaining), active ? null : old.active,
                active ? new ListTag() : old.items, !active && old.issued));
        locations.remove(site.id());
        ChunkKey chunk = new ChunkKey(site.dimension(), site.x() >> 4, site.z() >> 4);
        List<Site> indexed = chunks.get(chunk);
        indexed.remove(site);
        if (indexed.isEmpty()) chunks.remove(chunk);
    }
    private void persist(UUID owner, Record record) throws IOException {
        Files.createDirectories(directory);
        CompoundTag tag = new CompoundTag();
        tag.putInt("version", 1);
        tag.putBoolean("issued", record.issued);
        ListTag sites = new ListTag();
        for (Site site : record.sites) sites.addTag(site.encode());
        tag.putList("sites", sites);
        if (record.active != null) tag.putString("active", record.active.toString());
        tag.putList("items", record.items);
        Path temp = Files.createTempFile(directory, "grave-", ".tmp");
        try {
            try (var out = Files.newOutputStream(temp)) { NbtIo.writeCompressed(tag, out); }
            try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(temp, directory.resolve(owner + ".nbt"), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            owners.put(owner, record);
        } finally { Files.deleteIfExists(temp); }
    }
}
