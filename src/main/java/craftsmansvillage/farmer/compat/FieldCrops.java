package craftsmansvillage.farmer.compat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

import cpw.mods.fml.relauncher.ReflectionHelper;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Felder aus Vanilla, Pam's HarvestCraft und anderen Mods, deren Pflanzen auf {@link BlockCrops} aufbauen, dazu
 * Netherwarzen, Zuckerrohr, Kakao sowie Melonen, Kuerbisse und aehnliche Fruechte neben ihrem Stiel.
 */
class FieldCrops implements ICropHandler {

    private static final int CROP_RIPE = 7, WART_RIPE = 3, COCOA_RIPE = 2;
    private static final String PAM = "com.pam.harvestcraft.";

    /** Fruechte wie Melonen und Kuerbisse und der Stiel, an dem sie wachsen; auch aus anderen Mods. */
    private final Map<Block, Block> stems = new HashMap<>();

    /** Erst aufrufen, wenn alle Mods ihre Bloecke angemeldet haben. */
    FieldCrops() {
        for (Object o : Block.blockRegistry) {
            if (!(o instanceof BlockStem)) continue;
            Block fruit = ReflectionHelper.getPrivateValue(BlockStem.class, (BlockStem) o, "field_149877_a");
            if (fruit != null) stems.put(fruit, (Block) o);
        }
    }

    @Override
    public boolean isRipe(World world, Block block, int x, int y, int z) {
        if (block instanceof BlockCrops) return world.getBlockMetadata(x, y, z) >= CROP_RIPE;
        if (block instanceof BlockNetherWart) return world.getBlockMetadata(x, y, z) >= WART_RIPE;
        if (block == Blocks.cocoa) return BlockCocoa.func_149987_c(world.getBlockMetadata(x, y, z)) >= COCOA_RIPE;
        Block stem = stems.get(block);
        if (stem != null) return isBeside(world, stem, x, y, z);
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
        int meta = world.getBlockMetadata(x, y, z);
        List<ItemStack> drops = block.getDrops(world, x, y, z, meta, 0);
        boolean cocoa = block == Blocks.cocoa;
        // Eine der drei Bohnen bleibt als Saatgut am Stamm
        if (cocoa && !drops.isEmpty()) ModPlants.takeOne(drops, 0);
        boolean replant = block instanceof BlockCrops || block instanceof BlockNetherWart;
        // Bei Pam's kostet die Ernte per Rechtsklick kein Saatgut
        if (replant && !block.getClass()
            .getName()
            .startsWith(PAM)) takeSeed(world, block, x, y, z, drops);
        if (!box.store(drops)) return false;
        if (cocoa) world.setBlockMetadataWithNotify(x, y, z, BlockDirectional.getDirection(meta), 2);
        else if (replant) world.setBlockMetadataWithNotify(x, y, z, 0, 2);
        else world.setBlockToAir(x, y, z);
        return true;
    }

    /** Ein Saatgut aus der Ernte wird gleich wieder eingepflanzt. */
    static void takeSeed(World world, Block block, int x, int y, int z, List<ItemStack> drops) {
        for (int i = 0; i < drops.size(); i++) {
            ItemStack s = drops.get(i);
            if (s == null || !(s.getItem() instanceof IPlantable)
                || ((IPlantable) s.getItem()).getPlant(world, x, y, z) != block) continue;
            ModPlants.takeOne(drops, i);
            return;
        }
    }
}
