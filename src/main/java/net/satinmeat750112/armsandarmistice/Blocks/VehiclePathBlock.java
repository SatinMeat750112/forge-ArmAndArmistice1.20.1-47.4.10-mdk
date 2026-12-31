package net.satinmeat750112.armsandarmistice.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.satinmeat750112.armsandarmistice.admin.WinterWeather;

/** Staggered local recovery; no world scans or ticking block entities. */
public final class VehiclePathBlock extends Block {
    public static final IntegerProperty WEAR = IntegerProperty.create("wear", 0, 3);
    public static final IntegerProperty REST = IntegerProperty.create("rest", 0, 3);
    public final int stage;
    public final boolean mud;
    public VehiclePathBlock(int stage, boolean mud) {
        super(Properties.copy(mud ? Blocks.MUD : Blocks.DIRT));
        this.stage=stage; this.mud=mud;
        registerDefaultState(stateDefinition.any().setValue(WEAR,0).setValue(REST,0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(WEAR,REST); }
    public static Block path(int stage) {
        return switch(stage) {
            case 1 -> ModBlocks.GRASS_PATH_STAGE1.get();
            case 2 -> ModBlocks.GRASS_PATH_STAGE2.get();
            case 3 -> ModBlocks.GRASS_PATH_STAGE3.get();
            default -> ModBlocks.GRASS_PATH_STAGE4.get();
        };
    }
    public static boolean rain(ServerLevel l, BlockPos p) {
        var above=p.above();
        return l.isRainingAt(above) && WinterWeather.precipitation(l,l.getBiome(above).value(),above)==Biome.Precipitation.RAIN;
    }
    @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
        super.onPlace(s,l,p,old,moving);
        if(!l.isClientSide) l.scheduleTick(p,this,400+l.random.nextInt(401));
    }
    @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource random) {
        if(!mud && stage>=3 && l.isRaining() && rain(l,p)) {
            l.setBlockAndUpdate(p,(stage==3?ModBlocks.VEHICLE_MUD_STAGE3:ModBlocks.VEHICLE_MUD_STAGE4).get().defaultBlockState());
            return;
        }
        if(mud) {
            // Only vehicle-created mud dries; natural mud is never touched.
            if(!l.isRaining() && !l.getBiome(p).is(Biomes.MANGROVE_SWAMP)) {
                l.setBlockAndUpdate(p,path(stage).defaultBlockState());
                return;
            }
        } else if(random.nextBoolean() && l.getMaxLocalRawBrightness(p.above())>=9 && !l.getBlockState(p.above()).isSolidRender(l,p.above())) {
            int rest=s.getValue(REST);
            if(rest==3) {
                l.setBlockAndUpdate(p,stage==1?Blocks.GRASS_BLOCK.defaultBlockState():path(stage-1).defaultBlockState());
                return;
            }
            // Counters do not affect rendering or neighbors; keep these writes server-side.
            l.setBlock(p,s.setValue(REST,rest+1),Block.UPDATE_KNOWN_SHAPE);
        }
        // Spread large road networks across ticks rather than synchronized five-second bursts.
        l.scheduleTick(p,this,400+random.nextInt(401));
    }
}
