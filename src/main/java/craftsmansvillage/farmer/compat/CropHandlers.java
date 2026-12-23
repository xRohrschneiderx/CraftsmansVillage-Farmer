package craftsmansvillage.farmer.compat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Alle Pflanzenarten der installierten Mods. */
public final class CropHandlers {

    private static final List<ICropHandler> HANDLERS = new ArrayList<>();

    private CropHandlers() {}

    /** In postInit aufrufen. Die Klassen zu IC2 und CropsNH duerfen nur mit der jeweiligen Mod geladen werden. */
    public static void init() {
        HANDLERS.add(new FieldCrops());
        if (Loader.isModLoaded("harvestcraft")) HANDLERS.add(new PamFruits());
        if (Loader.isModLoaded("IC2")) HANDLERS.add(new Ic2Crops());
        if (Loader.isModLoaded("cropsnh")) HANDLERS.add(new CropsNhCrops());
    }

    private static ICropHandler findRipe(World world, Block block, int x, int y, int z) {
        if (block == Blocks.air) return null;
        for (ICropHandler handler : HANDLERS) if (handler.isRipe(world, block, x, y, z)) return handler;
        return null;
    }

    public static boolean isRipe(World world, int x, int y, int z) {
        return findRipe(world, world.getBlock(x, y, z), x, y, z) != null;
    }

    /** Siehe {@link ICropHandler#harvest}; true auch, wenn es hier nichts mehr zu ernten gibt. */
    public static boolean harvest(World world, int x, int y, int z, TileFarmersBox box) {
        Block block = world.getBlock(x, y, z);
        ICropHandler handler = findRipe(world, block, x, y, z);
        return handler == null || handler.harvest(world, block, x, y, z, box);
    }
}
