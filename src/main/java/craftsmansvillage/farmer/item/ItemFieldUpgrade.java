package craftsmansvillage.farmer.item;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.FieldTier;

/** Vergroessert das Feld einer FarmersBox und wird dabei verbraucht. Schadenswert = Nummer der {@link FieldTier}. */
public class ItemFieldUpgrade extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemFieldUpgrade() {
        setUnlocalizedName(CraftsmansVillageFarmer.MODID + ".field_upgrade");
        setTextureName(CraftsmansVillageFarmer.MODID + ":field_upgrade");
        setHasSubtypes(true);
        setMaxDamage(0);
        // Die Box nimmt immer nur das naechste Upgrade an
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.tabMisc);
    }

    /** Die Stufe, auf die dieses Upgrade ausbaut, oder null. */
    public static FieldTier tierOf(ItemStack s) {
        if (s == null || !(s.getItem() instanceof ItemFieldUpgrade)) return null;
        int damage = s.getItemDamage();
        return damage > 0 && damage < FieldTier.values().length ? FieldTier.values()[damage] : null;
    }

    private static String suffix(int damage) {
        return "_" + FieldTier.byIndex(Math.max(1, damage))
            .name()
            .toLowerCase(Locale.ROOT);
    }

    @Override
    public String getUnlocalizedName(ItemStack s) {
        return getUnlocalizedName() + suffix(s.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 1; i < FieldTier.values().length; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack s, EntityPlayer player, List lines, boolean advanced) {
        FieldTier tier = tierOf(s);
        if (tier == null) return;
        lines.add(
            StatCollector.translateToLocalFormatted(getUnlocalizedName() + ".size", tier.fieldSize, tier.fieldSize));
        FieldTier previous = FieldTier.byIndex(tier.ordinal() - 1);
        if (previous != FieldTier.BASE) {
            lines.add(
                StatCollector.translateToLocalFormatted(
                    getUnlocalizedName() + ".needs",
                    new ItemStack(this, 1, previous.ordinal()).getDisplayName()));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[FieldTier.values().length];
        for (int i = 1; i < icons.length; i++) icons[i] = register.registerIcon(getIconString() + suffix(i));
        icons[0] = icons[1];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return icons[FieldTier.byIndex(damage)
            .ordinal()];
    }
}
