package craftsmansvillage.farmer.block;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.compat.GtnhRecipes;
import craftsmansvillage.farmer.item.ItemFarmersBox;
import craftsmansvillage.farmer.item.ItemFieldUpgrade;
import craftsmansvillage.farmer.item.ItemGem;
import craftsmansvillage.farmer.item.ItemUpgradeTemplate;
import craftsmansvillage.farmer.tile.TileFarmersBox;
import craftsmansvillage.farmer.world.GemOreGenerator;

public final class ModBlocks {

    public static BlockFarmersBox farmersBox;
    public static ItemFieldUpgrade fieldUpgrade;
    public static Item upgradeTemplate, ruby, tanzanite;
    public static Block rubyOre, tanzaniteOre;

    private ModBlocks() {}

    public static void register() {
        farmersBox = new BlockFarmersBox();
        GameRegistry.registerBlock(farmersBox, ItemFarmersBox.class, "farmers_box");
        upgradeTemplate = new ItemUpgradeTemplate();
        GameRegistry.registerItem(upgradeTemplate, "upgrade_template");
        fieldUpgrade = new ItemFieldUpgrade();
        GameRegistry.registerItem(fieldUpgrade, "field_upgrade");
        GameRegistry.registerTileEntity(TileFarmersBox.class, "craftsmansvillagefarmer_farmers_box");
        registerOres();
    }

    private static void registerOres() {
        ruby = gem("ruby", "gemRuby");
        rubyOre = ore("ruby_ore", "oreRuby", ruby);
        tanzanite = gem("tanzanite", "gemTanzanite");
        tanzaniteOre = ore("tanzanite_ore", "oreTanzanite", tanzanite);
        // GT New Horizons bringt Rubin und Tansanit selbst mit und verteilt seine Erze nach eigenen Regeln
        if (!GtnhRecipes.isGtnh()) registerOreGenerators();
    }

    /** Hoehen wie beim Netherquarz und in der Insel des Endes. */
    private static void registerOreGenerators() {
        GameRegistry.registerWorldGenerator(
            new GemOreGenerator(rubyOre, Blocks.netherrack, GemOreGenerator.NETHER, 10, 118),
            0);
        GameRegistry
            .registerWorldGenerator(new GemOreGenerator(tanzaniteOre, Blocks.end_stone, GemOreGenerator.END, 4, 64), 0);
    }

    private static Item gem(String name, String oreName) {
        Item gem = new ItemGem(name);
        GameRegistry.registerItem(gem, name);
        OreDictionary.registerOre(oreName, gem);
        return gem;
    }

    private static Block ore(String name, String oreName, Item gem) {
        Block ore = new BlockGemOre(name, gem);
        GameRegistry.registerBlock(ore, name);
        OreDictionary.registerOre(oreName, ore);
        return ore;
    }

    public static void registerRecipes() {
        GameRegistry.addSmelting(rubyOre, new ItemStack(ruby), 1F);
        GameRegistry.addSmelting(tanzaniteOre, new ItemStack(tanzanite), 1F);
        boolean gtnh = GtnhRecipes.isGtnh();
        ItemStack box = new ItemStack(farmersBox);
        if (!gtnh || !GtnhRecipes.addFarmersBox(box)) addSimpleBox(box);
        ItemStack template = new ItemStack(upgradeTemplate);
        if (!gtnh || !GtnhRecipes.addTemplate(template)) {
            GameRegistry
                .addRecipe(new ShapedOreRecipe(template, "SSS", "SHS", "SSS", 'S', "stickWood", 'H', Items.iron_hoe));
        }
        for (FieldTier tier : FieldTier.values()) {
            if (tier == FieldTier.BASE) continue;
            ItemStack upgrade = fieldUpgrade.stack(tier);
            if (!gtnh || !GtnhRecipes.addUpgrade(upgrade, tier)) addSimpleUpgrade(upgrade, tier);
        }
    }

    /** Holzkiste mit Hacke. */
    private static void addSimpleBox(ItemStack result) {
        GameRegistry.addRecipe(
            new ShapedOreRecipe(result, "PHP", "PCP", "PPP", 'P', "plankWood", 'H', Items.iron_hoe, 'C', Blocks.chest));
    }

    /** Vorlage, eingefasst mit Stoecken und dem Material der Stufe. */
    private static void addSimpleUpgrade(ItemStack result, FieldTier tier) {
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                result,
                "MSM",
                "STS",
                "MSM",
                'M',
                tier.material,
                'S',
                "stickWood",
                'T',
                upgradeTemplate));
    }
}
