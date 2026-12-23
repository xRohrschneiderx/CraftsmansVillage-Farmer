package craftsmansvillage.farmer.compat;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Baumfruechte aus Pam's HarvestCraft (Original und GTNH-Fassung), ohne feste Abhaengigkeit.
 * Haengende Fruechte sind bei Metadata 2 reif. Bei Staemmen wie Ahorn und Zimt steht die Reife in den unteren
 * beiden Bits (3 = reif, 0 = traegt nie), die oberen speichern die Ausrichtung.
 */
class PamFruits implements ICropHandler {

    private static final int FRUIT_RIPE = 2, LOG_RIPE = 3, LOG_AXIS = 12;

    private static final Class<?> FRUIT = find("com.pam.harvestcraft.BlockPamFruit");
    private static final Class<?> LOG = find("com.pam.harvestcraft.BlockPamFruitingLog");
    private static final Field LOG_ITEM = findLogItem();

    @Override
    public boolean isRipe(World world, Block block, int x, int y, int z) {
        if (FRUIT != null && FRUIT.isInstance(block)) return world.getBlockMetadata(x, y, z) == FRUIT_RIPE;
        return isLog(block) && (world.getBlockMetadata(x, y, z) & LOG_RIPE) == LOG_RIPE && logItem(block) != null;
    }

    /** Setzt die Frucht wie bei der Ernte von Hand zurueck, sie waechst dann nach. */
    @Override
    public boolean harvest(World world, Block block, int x, int y, int z, TileFarmersBox box) {
        int meta = world.getBlockMetadata(x, y, z);
        boolean log = isLog(block);
        List<ItemStack> drops = log ? Collections.singletonList(logItem(block))
            : block.getDrops(world, x, y, z, meta, 0);
        if (!box.store(drops)) return false;
        world.setBlockMetadataWithNotify(x, y, z, log ? (meta & LOG_AXIS) + 1 : 0, 2);
        return true;
    }

    private static boolean isLog(Block block) {
        return LOG_ITEM != null && LOG.isInstance(block);
    }

    /** Das Feld ist im Original ein Item, in der GTNH-Fassung ein ItemStack. */
    private static ItemStack logItem(Block block) {
        try {
            Object value = LOG_ITEM.get(block);
            if (value instanceof ItemStack) return ((ItemStack) value).copy();
            return value instanceof Item ? new ItemStack((Item) value) : null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private static Field findLogItem() {
        if (LOG == null) return null;
        try {
            Field field = LOG.getDeclaredField("fruit");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            CraftsmansVillageFarmer.LOG.warn("Unknown HarvestCraft version, fruiting logs will not be harvested", e);
            return null;
        }
    }
}
