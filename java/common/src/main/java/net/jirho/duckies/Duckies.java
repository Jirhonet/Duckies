package net.jirho.duckies;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** What both loaders use. How each of them registers it is in DuckiesFabric and DuckiesNeoForge. */
public final class Duckies {
    public static final String MOD_ID = "duckies";

    private Duckies() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String path) {
        return ResourceKey.create(registry, id(path));
    }
}
