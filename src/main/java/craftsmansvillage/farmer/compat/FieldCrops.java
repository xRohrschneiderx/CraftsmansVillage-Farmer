package craftsmansvillage.farmer.compat;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Felder aus Vanilla, Pam's HarvestCraft und anderen Mods, deren Pflanzen auf {@link BlockCrops} aufbauen, dazu
 * Netherwarzen, Zuckerrohr sowie Melonen und Kuerbisse neben ihrem Stiel.
 */
class FieldCrops implements ICropHandler {

    private static final int CROP_RIPE = 7, WART_RIPE = 3;
    private static final String PAM = "com.pam.harvestcraft.";

    @Override
    public boolean isRipe(World world, Block block, int x, int y, int z) {
        if (block instanceof BlockCrops) return world.getBlockMetadata(x, y, z) >= CROP_RIPE;
        if (block instanceof BlockNetherWart) return world.getBlockMetadata(x, y, z) >= WART_RIPE;
        if (block == Blocks.melon_block) return isBeside(world, Blocks.melon_stem, x, y, z);
        if (block == Blocks.pumpkin) return isBeside(world, Blocks.pumpkin_stem, x, y, z);
        // Von oben nach unten, sonst fielen die oberen Teile zu Boden; das unterste bleibt stehen
        return block == Blocks.reeds && world.getBlock(x, y - 1, z) == Blocks.reeds
            && world.getBlock(x, y + 1, z) != Blocks.reeds;
    }

    private static boolean isBeside(World world, Block stem, int x, int y, int z) {
        return world.getBlock(x - 1, y, z) == stem || world.getBlock(x + 1, y, z) == stem
            || world.getBlock(x, y, z - 1) == stem
            || world.getBlock(x, y, z + 1) == stem;
    }

    @Override
    public boolean harvest(World world, Block block, int x, int y, int z, TileFarmersBox box) {
        List<ItemStack> drops = block.getDrops(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        boolean replant = block instanceof BlockCrops || block instanceof BlockNetherWart;
        // Bei Pam's kostet die Ernte per Rechtsklick kein Saatgut
        if (replant && !block.getClass()
            .getName()
            .startsWith(PAM)) takeSeed(world, block, x, y, z, drops);
        if (!box.store(drops)) return false;
        if (replant) world.setBlockMetadataWithNotify(x, y, z, 0, 2);
        else world.setBlockToAir(x, y, z);
        return true;
    }

    /** Ein Saatgut aus der Ernte wird gleich wieder eingepflanzt. */
    private static void takeSeed(World world, Block block, int x, int y, int z, List<ItemStack> drops) {
        for (int i = 0; i < drops.size(); i++) {
            ItemStack s = drops.get(i);
            if (s == null || !(s.getItem() instanceof IPlantable)
                || ((IPlantable) s.getItem()).getPlant(world, x, y, z) != block) continue;
            if (--s.stackSize <= 0) drops.remove(i);
            return;
        }
    }
}
