package craftsmansvillage.farmer.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import craftsmansvillage.farmer.CraftsmansVillageFarmer;

/** Edelstein aus einem {@link craftsmansvillage.farmer.block.BlockGemOre}. */
public class ItemGem extends Item {

    public ItemGem(String name) {
        setUnlocalizedName(CraftsmansVillageFarmer.MODID + "." + name);
        setTextureName(CraftsmansVillageFarmer.MODID + ":" + name);
        setCreativeTab(CreativeTabs.tabMaterials);
    }

    /** Wie ein Diamant als Bezahlung fuer das Leuchtfeuer. */
    @Override
    public boolean isBeaconPayment(ItemStack stack) {
        return true;
    }
}
