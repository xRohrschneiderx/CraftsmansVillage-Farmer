package craftsmansvillage.farmer.item;

import java.util.List;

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

/** Vergroessert das Feld einer FarmersBox und wird dabei verbraucht. Schadenswert = {@link FieldTier#id}. */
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
        FieldTier tier = FieldTier.byId(s.getItemDamage());
        return tier == FieldTier.BASE ? null : tier;
    }

    /** Das Upgrade, das zu dieser Stufe fuehrt. */
    public ItemStack stack(FieldTier tier) {
        return new ItemStack(this, 1, tier.id);
    }

    @Override
    public String getUnlocalizedName(ItemStack s) {
        return getUnlocalizedName() + "_"
            + FieldTier.byId(s.getItemDamage())
                .key();
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (FieldTier tier : FieldTier.values()) if (tier != FieldTier.BASE) list.add(stack(tier));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack s, EntityPlayer player, List lines, boolean advanced) {
        FieldTier tier = tierOf(s);
        if (tier == null) return;
        lines.add(
            StatCollector.translateToLocalFormatted(getUnlocalizedName() + ".size", tier.fieldSize, tier.fieldSize));
        if (tier.addsWorker()) lines.add(StatCollector.translateToLocal(getUnlocalizedName() + ".worker"));
        FieldTier previous = FieldTier.values()[tier.ordinal() - 1];
        if (previous != FieldTier.BASE) {
            lines.add(
                StatCollector
                    .translateToLocalFormatted(getUnlocalizedName() + ".needs", stack(previous).getDisplayName()));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        icons = new IIcon[FieldTier.values().length];
        for (FieldTier tier : FieldTier.values()) {
            if (tier != FieldTier.BASE) icons[tier.id] = register.registerIcon(getIconString() + "_" + tier.key());
        }
        icons[FieldTier.BASE.id] = icons[FieldTier.IRON.id];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return icons[FieldTier.byId(damage).id];
    }
}
