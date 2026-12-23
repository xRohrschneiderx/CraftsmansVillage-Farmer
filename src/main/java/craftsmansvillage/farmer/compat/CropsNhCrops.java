package craftsmansvillage.farmer.compat;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.gtnewhorizon.cropsnh.api.ICropStickTile;

import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Pflanzen auf CropsNH-Stangen; Ertrag wie bei der Ernte von Hand. */
class CropsNhCrops implements ICropHandler {

    private static final double YIELD = 1.0D;

    private static ICropStickTile tile(World world, Block block, int x, int y, int z) {
        if (!block.hasTileEntity(world.getBlockMetadata(x, y, z))) return null;
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof ICropStickTile ? (ICropStickTile) te : null;
    }

    @Override
    public boolean isRipe(World world, Block block, int x, int y, int z) {
        ICropStickTile tile = tile(world, block, x, y, z);
        return tile != null && tile.canHarvest();
    }

    @Override
    public boolean harvest(World world, Block block, int x, int y, int z, TileFarmersBox box) {
        // CropsNH wuerfelt den Ertrag und setzt die Pflanze in einem Schritt zurueck
        if (!box.hasFreeSlot()) return false;
        box.storeOrDrop(tile(world, block, x, y, z).harvest(YIELD), x, y, z);
        return true;
    }
}
