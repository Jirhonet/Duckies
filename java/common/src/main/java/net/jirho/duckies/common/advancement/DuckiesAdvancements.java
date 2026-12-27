package net.jirho.duckies.common.advancement;

import net.jirho.duckies.Duckies;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class DuckiesAdvancements {
    public static final Identifier WHAT_THE_DUCK = Duckies.id("what_the_duck");
    public static final Identifier LEMONADE_STAND = Duckies.id("lemonade_stand");
    public static final Identifier PEACE_WAS_NEVER_AN_OPTION = Duckies.id("peace_was_never_an_option");
    public static final Identifier I_LOVE_YOU = Duckies.id("i_love_you");

    private DuckiesAdvancements() {
    }

    public static void grant(ServerPlayer player, Identifier advancementId, String criterion) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(advancementId);
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }
}
