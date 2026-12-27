package net.jirho.duckies.gametest;

import java.util.function.Predicate;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.jirho.duckies.Duckies;
import net.jirho.duckies.common.entity.Duck;
import net.jirho.duckies.init.DuckiesEntities;
import net.jirho.duckies.init.DuckiesItems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.entity.EntityTypeTest;

/** Checks what a duck does, and makes pictures of ducks and duckweed in fabric/build/run/clientGameTest/screenshots. */
public final class DuckiesClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext client) {
        // Otherwise a window that is not visible waits for the screen with every frame.
        client.runOnClient(minecraft -> minecraft.options.enableVsync().set(false));
        try (TestSingleplayerContext world = client.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            commands(server, "gamerule spawn_mobs false", "difficulty easy", "gamemode creative @a", "fill -8 100 -8 8 108 8 air", "fill -8 95 -8 8 98 8 stone",
                    "fill -8 99 -8 8 99 8 grass_block", "fill -3 99 -3 3 99 0 water", "tp @a 0.5 100 4.5 180 25");
            client.waitTicks(20);

            pictures(client, server);
            behaviour(server);
        }
    }

    private static void pictures(ClientGameTestContext client, TestServerContext server) {
        commands(server, "setblock -2 100 -2 duckies:duckweed[flower_amount=1]", "setblock -1 100 -2 duckies:duckweed[flower_amount=2]",
                "setblock 1 100 -2 duckies:duckweed[flower_amount=3]", "setblock 2 100 -2 duckies:duckweed[flower_amount=4]",
                "summon duckies:duck -1.5 100 1.7 {NoAI:1b,Rotation:[20f,0f]}",
                "summon duckies:duck -0.5 100 1.7 {NoAI:1b,Rotation:[20f,0f],Age:-9999}",
                "summon duckies:duck 0.5 100 1.7 {NoAI:1b,Rotation:[-20f,0f],equipment:{mainhand:{id:golden_sword}}}",
                "summon duckies:duck 0.5 100 -1.5 {NoAI:1b,Rotation:[60f,0f]}");
        server.runOnServer(game -> {
            ServerPlayer player = player(game);
            Duck tame = DuckiesEntities.DUCK.create(player.level(), EntitySpawnReason.COMMAND);
            tame.snapTo(1.6, 100, 1.7, -30, 0);
            tame.tame(player);
            tame.setColor(DyeColor.BLUE);
            tame.setOrderedToSit(true);
            tame.setInSittingPose(true);
            tame.setNoAi(true);
            player.level().addFreshEntity(tame);
        });
        client.waitTicks(20);
        client.takeScreenshot("ducks");
        commands(server, "kill @e[type=duckies:duck]", "kill @e[type=item]");
        client.waitTicks(30);
        commands(server, "give @a duckies:duck_spawn_egg", "give @a duckies:duckweed",
                "summon duckies:duck 0.5 100 1.7 {NoAI:1b,Rotation:[50f,0f]}");
        server.runOnServer(game -> duck(game).setTimeToRemainAngry(1000));
        client.waitTicks(30);
        client.takeScreenshot("angry-duck-and-items");
        commands(server, "kill @e[type=duckies:duck]", "kill @e[type=item]", "clear @a");
    }

    private static void behaviour(TestServerContext server) {
        commands(server, "fill -8 99 -8 8 99 8 stone", "fill -8 100 -8 8 108 8 air", "summon duckies:duck 0.5 107 0.5");
        server.waitFor(game -> duck(game).onGround() && duck(game).getHealth() == 4);

        commands(server, "damage @e[type=duckies:duck,limit=1] 2 generic", "summon item 0.5 100 0.5 {Item:{id:wheat_seeds,count:3}}");
        waitForItem(server, Items.WHEAT_SEEDS);
        waitForItem(server, Items.AIR);
        expect(server, "food heals", game -> duck(game).getHealth() == 4);

        commands(server, "kill @e[type=item]", throwItem("id:potion,components:{potion_contents:{potion:swiftness}}"),
                "data modify entity @e[type=item,limit=1] Thrower set from entity @p UUID");
        waitForItem(server, Items.GLASS_BOTTLE);
        expect(server, "it drinks a potion", game -> !duck(game).getActiveEffects().isEmpty());
        expect(server, "that is an advancement", game -> has(game, "lemonade_stand"));

        commands(server, "kill @e[type=item]", "item replace entity @e[type=duckies:duck,limit=1] weapon.mainhand with air", throwItem("id:golden_sword"),
                "data modify entity @e[type=item,limit=1] Thrower set from entity @p UUID");
        waitForItem(server, Items.GOLDEN_SWORD);
        expect(server, "a sword is another advancement", game -> has(game, "peace_was_never_an_option"));

        server.runOnServer(game -> {
            for (int attempt = 0; attempt < 100 && !duck(game).isTame(); attempt++) {
                click(game, new ItemStack(DuckiesItems.DUCKWEED));
            }
        });
        expect(server, "duckweed tames it", game -> duck(game).isTame() && duck(game).isOrderedToSit() && has(game, "i_love_you"));
        server.runOnServer(game -> click(game, new ItemStack(Items.DYE.pick(DyeColor.BLUE))));
        expect(server, "dye colors it", game -> duck(game).getColor() == DyeColor.BLUE);
        server.runOnServer(game -> click(game, ItemStack.EMPTY));
        expect(server, "a click makes it stand up", game -> !duck(game).isOrderedToSit());
        server.runOnServer(game -> {
            Duck child = (Duck) duck(game).getBreedOffspring(player(game).level(), duck(game));
            check("a child has the owner and color of its parents", child.isTame() && child.isOwnedBy(player(game)) && child.getColor() == DyeColor.BLUE);
        });

        commands(server, "kill @e[type=item]", "gamemode survival @a", "damage @e[type=duckies:duck,limit=1] 99 player_attack by @p");
        server.waitFor(game -> game.overworld().getEntities(EntityTypeTest.forClass(Duck.class), duck -> true).isEmpty());
        expect(server, "slaying one is an advancement too", game -> has(game, "what_the_duck"));
        commands(server, "kill @e[type=item]", "tp @a 0.5 100 6.5", "summon duckies:duck 0.5 100 0.5");
        // Being hurt in its very first tick is the same to a mob as never.
        server.waitFor(game -> duck(game).tickCount > 5);
        commands(server, "damage @e[type=duckies:duck,limit=1] 1 player_attack by @p");
        server.waitFor(game -> player(game).getHealth() < 20, 400);
    }

    private static String throwItem(String item) {
        return "summon item 0.5 100 0.5 {PickupDelay:20,Item:{" + item + ",count:1}}";
    }

    private static void click(MinecraftServer game, ItemStack stack) {
        player(game).setItemInHand(InteractionHand.MAIN_HAND, stack);
        duck(game).mobInteract(player(game), InteractionHand.MAIN_HAND);
    }

    private static Duck duck(MinecraftServer game) {
        return game.overworld().getEntities(EntityTypeTest.forClass(Duck.class), duck -> true).getFirst();
    }

    private static ServerPlayer player(MinecraftServer game) {
        return game.getPlayerList().getPlayers().getFirst();
    }

    private static boolean has(MinecraftServer game, String advancement) {
        return player(game).getAdvancements().getOrStartProgress(game.getAdvancements().get(Duckies.id(advancement))).isDone();
    }

    private static void waitForItem(TestServerContext server, Item item) {
        server.waitFor(game -> duck(game).getMainHandItem().is(item), 400);
    }

    private static void commands(TestServerContext server, String... commands) {
        for (String command : commands) {
            server.runCommand(command);
        }
    }

    private static void expect(TestServerContext server, String what, Predicate<MinecraftServer> test) {
        check(what, server.computeOnServer(test::test));
    }

    private static void check(String what, boolean ok) {
        if (!ok) {
            throw new AssertionError(what);
        }
        System.out.println("ok: " + what);
    }
}
