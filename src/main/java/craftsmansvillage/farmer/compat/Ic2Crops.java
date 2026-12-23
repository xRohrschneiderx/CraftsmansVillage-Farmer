package craftsmansvillage.farmer.compat;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import craftsmansvillage.farmer.tile.TileFarmersBox;
import ic2.api.crops.CropCard;
import ic2.api.crops.ICropTile;

/** Pflanzen auf IC2-Stangen. Geerntet wird wie mit dem IC2-Erntegeraet erst bei der besten Groesse. */
class Ic2Crops implements ICropHandler {

    private static ICropTile tile(World world, Block block, int x, int y, int z) {
        if (!block.hasTileEntity(world.getBlockMetadata(x, y, z))) return null;
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof ICropTile ? (ICropTile) te : null;
    }

    @Override
    public boolean isRipe(World world, Block block, int x, int y, int z) {
        ICropTile tile = tile(world, block, x, y, z);
        CropCard crop = tile == null ? null : tile.getCrop();
        return crop != null && crop.canBeHarvested(tile) && tile.getSize() >= crop.getOptimalHavestSize(tile);
    }

    @Override
    public boolean harvest(World world, Block block, int x, int y, int z, TileFarmersBox box) {
        // IC2 wuerfelt den Ertrag und setzt die Pflanze in einem Schritt zurueck
        if (!box.hasFreeSlot()) return false;
        box.storeOrDrop(Arrays.asList(tile(world, block, x, y, z).harvest_automated(false)), x, y, z);
        return true;
    }
}
