# How the Duckies mod works

Ducks and duckweed, ported from the Java version in `../java` (when that was for Minecraft 1.21.5).

```
content.blood   the blocks, items, sounds and the entity, for Marrow
rules.blood     colors, ages, angles, what is saved and what is sent      no game needed, tested in tests.blood
server.blood    how a duck lives: one thing to do per tick, see `Server.choose`
weed.blood      placing, growing and breaking duckweed, also when a world is made
client.blood    draws the ducks
lib.blood       the hooks
```

Textures, models, sounds, texts, tags, loot tables and most advancements are in `../shared`, together with the Java version. `marrow/mod` puts them next to this code.

## Ducks

- Marrow gives an entity a body, health and a way to walk somewhere, but no behaviour. All of that is in `server.blood`. The order in
  `choose` is that of the goals in the original.
- `Nature` is what a duck is: color, owner, age, anger. It is saved with the entity, as 44 bytes that start with a version.
- The client gets a `Seen` for each duck, when it changes and every two seconds. Marrow tells it nothing about heads, so where the
  duck looks is in there too, and the client works out the turning of head and body itself.
- A duck is drawn as item models from `items/duck/`, attached to the entity. A tame one has its own models in
  gray, that a dye colors. Do not put those over the yellow ones: the yellow then shows at the edges and through the eyes.
- A duckling is made with its `Nature` already saved in it (`Nature.snbt`), and `meet` reads that.
- Ducks do nothing while no player is within 64 blocks and none can see them.

What is different from the original: ducks of one owner do not fight each other, duckweed in rivers does not check whether the
biome ends there, and walking makes the sound of the ground.

## What bites

- `component_intern_client` refuses components that are not in the order of their hashes, without saying so. The old look then stays
  on the duck, frozen. `component_intern_snbt_client` takes text and sorts them itself.
- `BEV_NEIGHBOR_CHANGED` comes before Marrow knows the new block. So duckweed looks one tick later whether it still lies on something.
- The death event comes after Minecraft dropped the loot. What a duck holds is dropped when the damage is known to be enough.
- An item with the id of a block is always the item of that block. The flags `ITEM_USE_ON_HOOK` and `ITEM_CONSUME_*` give the click to us.
- The client does not know that a click was for a duck, and also tries the other hand and the item. `Server.clicks` ignores those.
- `ENT_FLOAT` makes ducks swim, and find their way across water. How fast is `PADDLE`, for the attribute `minecraft:water_movement_efficiency`.
  Minecraft lets such a small animal jump out of the water all the time, with a splash each time. `bob` slows it down near the surface, and gives
  it a push when it hops onto a bank. Do not set `TRAIT_WALK_ON_WATER`: that keeps it out of the water.
- Lookup does not know who owns a duck.

## Testing

`marrow/mod test` for the rules. The rest is tested in a real game, by the suite `duckies` of the modpack Singularity (`tools/test game duckies`):
`plants`, `alone` and `family`. A duck to click sits in a hole at the feet of the player. Move the player before a tame duck, or it jumps
back to where the player was. Saving is in `restart.py` there.

Where ducks and duckweed appear is in `data/duckies/marrow_worldgen/biome_modifiers.json`, and has no test of its own. To look at it, add a
data pack to a test world with a dimension of noise `minecraft:overworld` and one fixed biome, `minecraft:river` or `minecraft:swamp`.
Minecraft asks for a click before it opens such a world, so `tools/game.sh start` of Singularity waits for that.
