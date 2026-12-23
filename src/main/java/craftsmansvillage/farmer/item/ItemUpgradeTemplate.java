package craftsmansvillage.farmer.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import craftsmansvillage.farmer.CraftsmansVillageFarmer;

/** Grundlage fuer jedes {@link ItemFieldUpgrade}. */
public class ItemUpgradeTemplate extends Item {

    public ItemUpgradeTemplate() {
        setUnlocalizedName(CraftsmansVillageFarmer.MODID + ".upgrade_template");
        setTextureName(CraftsmansVillageFarmer.MODID + ":upgrade_template");
        setCreativeTab(CreativeTabs.tabMisc);
    }
}
