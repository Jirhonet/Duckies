package net.jirho.duckies.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DuckweedBlock extends LilyPadBlock implements BonemealableBlock {
    public static final int MAX_AMOUNT = 4;
    public static final IntegerProperty FLOWER_AMOUNT = IntegerProperty.create("flower_amount", 1, MAX_AMOUNT);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public DuckweedBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FLOWER_AMOUNT, 1)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier,
            boolean isPrecise) {
        // Boats do not break it, unlike lily pads.
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FLOWER_AMOUNT, FACING);
    }

    @Override
    protected boolean mayPlaceOn(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        FluidState fluidAtPlacement = blockGetter.getFluidState(blockPos.above());
        if (fluidAtPlacement.getType() != Fluids.EMPTY) {
            return false;
        }

        FluidState fluidState = blockGetter.getFluidState(blockPos);
        if (fluidState.getType() == Fluids.WATER || blockState.is(Blocks.ICE) || blockState.is(Blocks.FROSTED_ICE)) {
            return true;
        }

        return Block.canSupportRigidBlock(blockGetter, blockPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (level.getFluidState(pos).getType() == Fluids.WATER) {
            return false;
        }

        return super.canSurvive(state, level, pos);
    }

    public static BlockPos findWaterColumnSurface(BlockGetter level, BlockPos waterPos) {
        if (!level.getFluidState(waterPos).is(FluidTags.WATER)) {
            return null;
        }

        BlockPos surface = waterPos;
        while (level.getFluidState(surface.above()).is(FluidTags.WATER)) {
            surface = surface.above();
        }

        return surface;
    }

    public static BlockPlaceContext adjustPlacementContext(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState existing = level.getBlockState(pos);

        if (existing.getBlock() instanceof DuckweedBlock) {
            return context;
        }

        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            BlockPos surface = findWaterColumnSurface(level, pos);
            if (surface == null) {
                return null;
            }

            BlockPos above = surface.above();
            if (level.getBlockState(above).canBeReplaced(context)) {
                return BlockPlaceContext.at(context, above, Direction.DOWN);
            }
            return null;
        }

        if (!level.getFluidState(pos).isEmpty()) {
            return null;
        }

        return context;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        if (level.getFluidState(pos).getType() == Fluids.WATER) {
            return null;
        }

        BlockState existing = level.getBlockState(pos);
        if (existing.is(this)) {
            return existing.setValue(FLOWER_AMOUNT, Math.min(MAX_AMOUNT, existing.getValue(FLOWER_AMOUNT) + 1));
        }

        BlockState state = super.getStateForPlacement(context);
        if (state == null) {
            return null;
        }

        return state
                .setValue(FLOWER_AMOUNT, 1)
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.isSecondaryUseActive()
                && context.getItemInHand().is(this.asItem())
                && state.getValue(FLOWER_AMOUNT) < MAX_AMOUNT
                || state.canBeReplaced()
                        && (context.getItemInHand().isEmpty() || !context.getItemInHand().is(this.asItem()));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(this.asItem()) && state.getValue(FLOWER_AMOUNT) < MAX_AMOUNT) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(FLOWER_AMOUNT, state.getValue(FLOWER_AMOUNT) + 1), 3);
                state.getSounds(level).placeSound().ifPresent(sound -> level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D,
                        pos.getZ() + 0.5D, sound, SoundSource.BLOCKS, 1.0F, 1.0F));
                stack.consume(1, player);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int amount = state.getValue(FLOWER_AMOUNT);
        Direction facing = state.getValue(FACING);
        VoxelShape shape = Shapes.empty();

        for (int patch = 1; patch <= amount; patch++) {
            shape = Shapes.or(shape, patch(patch, facing));
        }

        return shape;
    }

    private static VoxelShape patch(int patch, Direction facing) {
        double x1;
        double z1;
        double x2;
        double z2;

        switch (patch) {
            case 2 -> {
                x1 = 0.0;
                z1 = 8.0;
                x2 = 8.0;
                z2 = 16.0;
            }
            case 3 -> {
                x1 = 8.0;
                z1 = 8.0;
                x2 = 16.0;
                z2 = 16.0;
            }
            case 4 -> {
                x1 = 8.0;
                z1 = 0.0;
                x2 = 16.0;
                z2 = 8.0;
            }
            default -> {
                x1 = 0.0;
                z1 = 0.0;
                x2 = 8.0;
                z2 = 8.0;
            }
        }

        return rotateBox(x1, z1, x2, z2, facing);
    }

    private static VoxelShape rotateBox(double x1, double z1, double x2, double z2, Direction facing) {
        return switch (facing) {
            case EAST -> box(16.0 - z2, 0.0, x1, 16.0 - z1, 1.0, x2);
            case SOUTH -> box(16.0 - x2, 0.0, 16.0 - z2, 16.0 - x1, 1.0, 16.0 - z1);
            case WEST -> box(z1, 0.0, 16.0 - x2, z2, 1.0, 16.0 - x1);
            default -> box(x1, 0.0, z1, x2, 1.0, z2);
        };
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.AIR && !this.hasCollision;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        int amount = state.getValue(FLOWER_AMOUNT);
        if (amount < MAX_AMOUNT) {
            level.setBlock(pos, state.setValue(FLOWER_AMOUNT, amount + 1), 2);
        } else {
            popResource(level, pos, new ItemStack(this.asItem(), 1));
        }
    }
}
