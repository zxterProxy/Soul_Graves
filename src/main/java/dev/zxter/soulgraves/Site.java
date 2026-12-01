package dev.zxter.soulgraves;

import com.mojang.nbt.tags.CompoundTag;
import java.util.UUID;

record Site(UUID id, int dimension, int x, int y, int z) {
    CompoundTag encode() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id.toString());
        tag.putInt("dimension", dimension);
        tag.putInt("x", x); tag.putInt("y", y); tag.putInt("z", z);
        return tag;
    }
    static Site decode(CompoundTag tag) {
        return new Site(UUID.fromString(tag.getString("id")), tag.getInteger("dimension"),
                tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
    }
}
