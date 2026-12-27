package net.jirho.duckies.init;

import java.util.function.BiConsumer;

import net.jirho.duckies.Duckies;
import net.jirho.duckies.common.entity.Duck;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class DuckiesEntities {
    public static final EntityType<Duck> DUCK = EntityType.Builder.of(Duck::new, MobCategory.CREATURE)
            .sized(0.4F, 0.4F)
            .build(Duckies.key(Registries.ENTITY_TYPE, "duck"));

    private DuckiesEntities() {
    }

    public static void register(BiConsumer<Identifier, EntityType<?>> registry) {
        registry.accept(Duckies.id("duck"), DUCK);
    }
}
