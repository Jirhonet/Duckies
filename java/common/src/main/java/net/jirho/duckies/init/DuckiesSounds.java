package net.jirho.duckies.init;

import java.util.List;
import java.util.function.BiConsumer;

import net.jirho.duckies.Duckies;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class DuckiesSounds {
    public static final SoundEvent DUCK_AMBIENT = sound("entity.duck.ambient");
    public static final SoundEvent DUCK_HURT = sound("entity.duck.hurt");
    public static final SoundEvent DUCK_DEATH = sound("entity.duck.death");
    public static final SoundEvent DUCK_ATTACK = sound("entity.duck.attack");

    private DuckiesSounds() {
    }

    public static void register(BiConsumer<Identifier, SoundEvent> registry) {
        for (SoundEvent sound : List.of(DUCK_AMBIENT, DUCK_HURT, DUCK_DEATH, DUCK_ATTACK)) {
            registry.accept(sound.location(), sound);
        }
    }

    private static SoundEvent sound(String path) {
        return SoundEvent.createVariableRangeEvent(Duckies.id(path));
    }
}
