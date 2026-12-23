package craftsmansvillage.farmer.compat;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.FieldTier;

/**
 * Rezepte fuer GT New Horizons: die Box mit dem Crop Manager (LV) aus CropsNH, die Upgrades mit den Kondensatoren aus
 * Ender IO. Fehlt eine Zutat, meldet die Methode false und es bleibt beim einfachen Rezept.
 */
public final class GtnhRecipes {

    private static final String CORE_MOD = "dreamcraft";
    private static final String CROPS_NH_ITEMS = "com.gtnewhorizon.cropsnh.api.CropsNHItemList";
    private static final String SCREW = "screwSteel", HAMMER = "craftingToolHardHammer",
        SCREWDRIVER = "craftingToolScrewdriver";

    private GtnhRecipes() {}

    public static boolean isGtnh() {
        return Loader.isModLoaded(CORE_MOD);
    }

    public static boolean addFarmersBox(ItemStack result) {
        ItemStack manager = cropManager();
        if (manager == null) return missing("Crop Manager");
        if (!hasOres(SCREW, HAMMER, SCREWDRIVER)) return false;
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                result,
                "SHS",
                "PMP",
                "dCh",
                'S',
                SCREW,
                'H',
                Items.iron_hoe,
                'P',
                "plankWood",
                'M',
                manager,
                'C',
                Blocks.chest,
                'd',
                SCREWDRIVER,
                'h',
                HAMMER));
        return true;
    }

    public static boolean addUpgrade(ItemStack result, FieldTier tier) {
        // Schadenswert 0 = Basic, 1 = Double-Layer, 2 = Octadic: ein Kondensator je Stufe
        Item capacitor = GameRegistry.findItem("EnderIO", "itemBasicCapacitor");
        if (capacitor == null) return missing("Ender IO capacitor");
        String plate = "plate" + tier.material.replaceFirst("^(ingot|gem)", "");
        if (!hasOres(plate, SCREW, HAMMER, SCREWDRIVER)) return false;
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                result,
                "SPd",
                "PCP",
                "hPS",
                'S',
                SCREW,
                'P',
                plate,
                'C',
                new ItemStack(capacitor, 1, tier.ordinal() - 1),
                'd',
                SCREWDRIVER,
                'h',
                HAMMER));
        return true;
    }

    /** Ueber Reflection, weil die Liste Klassen aus GregTech braucht, die es beim Bauen nicht gibt. */
    private static ItemStack cropManager() {
        try {
            Class<?> list = Class.forName(CROPS_NH_ITEMS);
            Object entry = list.getField("CropManager_LV")
                .get(null);
            if (!(Boolean) list.getMethod("hasBeenSet")
                .invoke(entry)) return null;
            return (ItemStack) list.getMethod("get", long.class, Object[].class)
                .invoke(entry, 1L, new Object[0]);
        } catch (ReflectiveOperationException | LinkageError e) {
            CraftsmansVillageFarmer.LOG.warn("Could not look up the Crop Manager of CropsNH", e);
            return null;
        }
    }

    private static boolean hasOres(String... names) {
        for (String name : names) {
            if (OreDictionary.getOres(name)
                .isEmpty()) return missing(name);
        }
        return true;
    }

    private static boolean missing(String what) {
        CraftsmansVillageFarmer.LOG.warn(what + " not found, using the simple recipe instead of the GTNH one");
        return false;
    }
}
