package com.prehistorica.flora;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.prehistorica.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Prehistoric tree sapling that grows into bespoke Jurassic/Mesozoic trees:
 *   - "ginkgo":    Broad golden-yellow dome canopy with subtle branching limbs
 *   - "araucaria": Tall tiered Monkey Puzzle conifer with sweeping horizontal needle whorls
 *   - "cycad":     Stout armored tropical palm trunk crowned with arching radiating fronds
 */
public class PrehistoricSaplingBlock extends VegetationBlock implements BonemealableBlock {
    public static final MapCodec<PrehistoricSaplingBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("tree_kind").forGetter(b -> b.treeKind),
            propertiesCodec()
    ).apply(instance, PrehistoricSaplingBlock::new));

    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    private final String treeKind;

    public PrehistoricSaplingBlock(String treeKind, Properties properties) {
        super(properties);
        this.treeKind = treeKind;
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(7) == 0) {
            advanceTree(level, pos, state, random);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.45f;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        advanceTree(level, pos, state, random);
    }

    private void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), Block.UPDATE_NONE);
            return;
        }
        growTree(level, pos, random);
    }

    private boolean canReplace(ServerLevel level, BlockPos pos) {
        BlockState existing = level.getBlockState(pos);
        return existing.isAir() || existing.is(BlockTags.LEAVES) || existing.canBeReplaced() || existing.getBlock() instanceof PrehistoricSaplingBlock;
    }

    private void placeLog(ServerLevel level, BlockPos pos, BlockState log) {
        if (canReplace(level, pos)) {
            level.setBlock(pos, log, Block.UPDATE_ALL);
        }
    }

    private void placeLeaf(ServerLevel level, BlockPos pos, BlockState leaf) {
        if (level.getBlockState(pos).isAir() || level.getBlockState(pos).canBeReplaced()) {
            level.setBlock(pos, leaf, Block.UPDATE_ALL);
        }
    }

    private void growTree(ServerLevel level, BlockPos origin, RandomSource random) {
        switch (treeKind) {
            case "ginkgo" -> growGinkgo(level, origin, random);
            case "araucaria" -> growAraucaria(level, origin, random);
            case "cycad" -> growCycad(level, origin, random);
            default -> growGinkgo(level, origin, random);
        }
    }

    private void growGinkgo(ServerLevel level, BlockPos origin, RandomSource random) {
        int height = 6 + random.nextInt(3); // 6..8 tall
        for (int y = 1; y <= height + 2; y++) {
            if (!canReplace(level, origin.above(y))) {
                return;
            }
        }
        BlockState log = ModBlocks.GINKGO_LOG.get().defaultBlockState();
        BlockState leaf = ModBlocks.GINKGO_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);

        level.removeBlock(origin, false);
        for (int y = 0; y < height; y++) {
            placeLog(level, origin.above(y), log);
        }
        // Golden rounded multi-layer fan canopy
        int top = height - 1;
        for (int dy = -2; dy <= 2; dy++) {
            int radius = dy == 2 ? 1 : dy == 1 ? 2 : dy == -2 ? 2 : 3;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dz == 0 && dy <= 0) {
                        continue;
                    }
                    int distSq = dx * dx + dz * dz;
                    if (distSq <= radius * radius + (dy == 0 ? 1 : 0)) {
                        if (Math.abs(dx) == radius && Math.abs(dz) == radius && random.nextBoolean()) {
                            continue;
                        }
                        placeLeaf(level, origin.offset(dx, top + dy, dz), leaf);
                    }
                }
            }
        }
        // Small upper side branches inside canopy
        placeLog(level, origin.offset(1, top - 1, 0), log);
        placeLog(level, origin.offset(-1, top - 1, 0), log);
    }

    private void growAraucaria(ServerLevel level, BlockPos origin, RandomSource random) {
        int height = 10 + random.nextInt(4); // 10..13 tall towering Jurassic pine!
        for (int y = 1; y <= height + 2; y++) {
            if (!canReplace(level, origin.above(y))) {
                return;
            }
        }
        BlockState log = ModBlocks.ARAUCARIA_LOG.get().defaultBlockState();
        BlockState leaf = ModBlocks.ARAUCARIA_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);

        level.removeBlock(origin, false);
        for (int y = 0; y < height; y++) {
            placeLog(level, origin.above(y), log);
        }

        // Iconic tiered horizontal Araucaria (Monkey Puzzle) needle whorls!
        int[] whorlOffsets = {height - 6, height - 3, height - 1};
        int[] whorlRadii = {3, 3, 2};
        for (int w = 0; w < whorlOffsets.length; w++) {
            int wy = whorlOffsets[w];
            int r = whorlRadii[w];
            if (wy < 3) continue;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int manhattan = Math.abs(dx) + Math.abs(dz);
                    boolean onArm = (dx == 0 || dz == 0) && manhattan <= r;
                    boolean onDiag = Math.abs(dx) == Math.abs(dz) && Math.abs(dx) <= r - 1;
                    boolean core = manhattan <= r - 1;
                    if (onArm || onDiag || core) {
                        placeLeaf(level, origin.offset(dx, wy, dz), leaf);
                        if (onArm && manhattan == r) {
                            // Subtle upturned Monkey Puzzle tips!
                            placeLeaf(level, origin.offset(dx, wy + 1, dz), leaf);
                        }
                    }
                }
            }
        }
        // Flat umbrella crown cap
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                placeLeaf(level, origin.offset(dx, height, dz), leaf);
            }
        }
        placeLeaf(level, origin.above(height + 1), leaf);
    }

    private void growCycad(ServerLevel level, BlockPos origin, RandomSource random) {
        int height = 3 + random.nextInt(3); // 3..5 stout armored Mesozoic palm trunk!
        for (int y = 1; y <= height + 2; y++) {
            if (!canReplace(level, origin.above(y))) {
                return;
            }
        }
        BlockState log = ModBlocks.CYCAD_LOG.get().defaultBlockState();
        BlockState leaf = ModBlocks.CYCAD_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);

        level.removeBlock(origin, false);
        for (int y = 0; y < height; y++) {
            placeLog(level, origin.above(y), log);
        }
        // Radiating palm frond crown (4 cardinal arching fronds + 4 diagonal shorter fronds + central rosette)
        placeLeaf(level, origin.above(height), leaf);
        int[][] cardinals = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dir : cardinals) {
            placeLeaf(level, origin.offset(dir[0], height, dir[1]), leaf);
            placeLeaf(level, origin.offset(dir[0] * 2, height, dir[1] * 2), leaf);
            placeLeaf(level, origin.offset(dir[0] * 3, height - 1, dir[1] * 3), leaf);
            placeLeaf(level, origin.offset(dir[0], height + 1, dir[1]), leaf);
        }
        int[][] diagonals = {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
        for (int[] dir : diagonals) {
            placeLeaf(level, origin.offset(dir[0], height, dir[1]), leaf);
            placeLeaf(level, origin.offset(dir[0] * 2, height - 1, dir[1] * 2), leaf);
        }
    }
}
