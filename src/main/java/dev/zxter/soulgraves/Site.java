package dev.zxter.soulgraves;

import com.mojang.nbt.tags.CompoundTag;
import java.util.UUID;

record Site(UUID id, int dimension, int x, double floorY, int z) {
    int y() { return (int)Math.floor(floorY); }

    CompoundTag encode() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id.toString());
        tag.putInt("dimension", dimension);
        tag.putInt("x", x); tag.putInt("y", y()); tag.putDouble("floorY", floorY); tag.putInt("z", z);
        return tag;
    }
    static Site decode(CompoundTag tag) {
        return new Site(UUID.fromString(tag.getString("id")), tag.getInteger("dimension"),
                tag.getInteger("x"), tag.containsKey("floorY") ? tag.getDouble("floorY") : tag.getInteger("y"), tag.getInteger("z"));
    }
}
