package craftsmansvillage.farmer.block;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.compat.GtnhRecipes;
import craftsmansvillage.farmer.item.ItemFarmersBox;
import craftsmansvillage.farmer.item.ItemFieldUpgrade;
import craftsmansvillage.farmer.tile.TileFarmersBox;

public final class ModBlocks {

    public static BlockFarmersBox farmersBox;
    public static ItemFieldUpgrade fieldUpgrade;

    private ModBlocks() {}

    public static void register() {
        farmersBox = new BlockFarmersBox();
        GameRegistry.registerBlock(farmersBox, ItemFarmersBox.class, "farmers_box");
        fieldUpgrade = new ItemFieldUpgrade();
        GameRegistry.registerItem(fieldUpgrade, "field_upgrade");
        GameRegistry.registerTileEntity(TileFarmersBox.class, "craftsmansvillagefarmer_farmers_box");
    }

    public static void registerRecipes() {
        boolean gtnh = GtnhRecipes.isGtnh();
        ItemStack box = new ItemStack(farmersBox);
        if (!gtnh || !GtnhRecipes.addFarmersBox(box)) addSimpleBox(box);
        for (FieldTier tier : FieldTier.values()) {
            if (tier.material == null) continue;
            ItemStack upgrade = new ItemStack(fieldUpgrade, 1, tier.ordinal());
            if (!gtnh || !GtnhRecipes.addUpgrade(upgrade, tier)) addSimpleUpgrade(upgrade, tier);
        }
    }

    /** Holzkiste mit Hacke. */
    private static void addSimpleBox(ItemStack result) {
        GameRegistry.addRecipe(
            new ShapedOreRecipe(result, "PHP", "PCP", "PPP", 'P', "plankWood", 'H', Items.iron_hoe, 'C', Blocks.chest));
    }

    /** Hacke in einem Rahmen aus Brettern und dem Material der Stufe. */
    private static void addSimpleUpgrade(ItemStack result, FieldTier tier) {
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                result,
                "PMP",
                "MHM",
                "PMP",
                'P',
                "plankWood",
                'M',
                tier.material,
                'H',
                Items.iron_hoe));
    }
}
