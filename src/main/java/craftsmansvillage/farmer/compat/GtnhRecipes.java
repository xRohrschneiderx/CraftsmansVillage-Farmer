package craftsmansvillage.farmer.compat;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.block.ModBlocks;

/**
 * Rezepte fuer GT New Horizons, alle im Assembler: die Box mit dem Crop Manager (LV) aus CropsNH, die Upgrades mit
 * Bauteilen ihrer Spannung (siehe {@link FieldTier#voltage}). Fehlt eine Zutat, meldet die Methode false und es bleibt
 * beim einfachen Rezept.
 */
public final class GtnhRecipes {

    private static final String CORE_MOD = "dreamcraft", GREGTECH = "gregtech";
    private static final String CROPS_NH_ITEMS = "com.gtnewhorizon.cropsnh.api.CropsNHItemList";
    private static final String SCREW = "screwSteel", STICK = "stickWood", PLANK = "plankWood";
    /** Schaltkreise im Erzlexikon von LV bis IV. */
    private static final String[] CIRCUITS = { "circuitBasic", "circuitGood", "circuitAdvanced", "circuitData",
        "circuitElite" };
    private static final int LV = 1;
    private static final int TEMPLATE_SECONDS = 5, BOX_SECONDS = 10, UPGRADE_SECONDS = 20;
    /** Loetzinn je Upgrade in mB, ein Barren. */
    private static final int SOLDER = 144;

    private GtnhRecipes() {}

    public static boolean isGtnh() {
        return Loader.isModLoaded(CORE_MOD) && Loader.isModLoaded(GREGTECH);
    }

    public static boolean addFarmersBox(ItemStack result) {
        ItemStack manager = cropManager();
        if (manager == null) return missing("Crop Manager");
        if (!hasOres(SCREW, PLANK)) return false;
        return assemble(
            result,
            LV,
            BOX_SECONDS,
            0,
            manager,
            new ItemStack(Blocks.chest),
            new ItemStack(Items.iron_hoe),
            ore(PLANK, 4),
            ore(SCREW, 4));
    }

    public static boolean addTemplate(ItemStack result) {
        if (!hasOres(STICK)) return false;
        return assemble(result, LV, TEMPLATE_SECONDS, 0, new ItemStack(Items.iron_hoe), ore(STICK, 8));
    }

    /** Stufen mit einem weiteren Dorfbewohner brauchen einen Roboterarm, die anderen nur ein Foerderband. */
    public static boolean addUpgrade(ItemStack result, FieldTier tier) {
        Item capacitor = GameRegistry.findItem("EnderIO", "itemBasicCapacitor");
        if (capacitor == null) return missing("Ender IO capacitor");
        String circuit = CIRCUITS[tier.voltage - 1];
        if (!hasOres(tier.plate, SCREW, circuit)) return false;
        try {
            ItemStack part = GregTechAssembler.part(tier.voltage, tier.addsWorker());
            // Basic, Double-Layer, Octadic, Crystalline und Melodic Capacitor entsprechen in GTNH genau LV bis IV
            return assemble(
                result,
                tier.voltage,
                UPGRADE_SECONDS,
                SOLDER,
                new ItemStack(ModBlocks.upgradeTemplate),
                part,
                new ItemStack(capacitor, 1, tier.voltage - 1),
                ore(tier.plate, 4),
                ore(circuit, 2),
                ore(SCREW, 4));
        } catch (LinkageError e) {
            return incompatible(e);
        }
    }

    private static Object[] ore(String name, int amount) {
        return new Object[] { name, amount };
    }

    private static boolean assemble(ItemStack result, int voltage, int seconds, int solder, Object... inputs) {
        try {
            return GregTechAssembler.add(result, voltage, seconds, solder, inputs) || missing("Assembler recipe part");
        } catch (LinkageError e) {
            return incompatible(e);
        }
    }

    private static boolean incompatible(LinkageError e) {
        CraftsmansVillageFarmer.LOG.warn("This GregTech version is not supported, using the simple recipe", e);
        return false;
    }

    /** Ueber Reflection, damit der Crop Manager auch bei Aenderungen an CropsNH nicht den Start verhindert. */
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
