package craftsmansvillage.farmer.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.block.BlockFarmersBox;

/** Die abgebaute Box behaelt ihre Ausbaustufe im Schadenswert, siehe {@link BlockFarmersBox#damage}. */
public class ItemFarmersBox extends ItemBlock {

    public ItemFarmersBox(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack s, EntityPlayer player, List lines, boolean advanced) {
        FieldTier tier = BlockFarmersBox.tier(s.getItemDamage());
        lines.add(
            StatCollector.translateToLocalFormatted(getUnlocalizedName() + ".size", tier.fieldSize, tier.fieldSize));
        lines.add(StatCollector.translateToLocalFormatted(getUnlocalizedName() + ".workers", tier.maxWorkers()));
        lines.add(StatCollector.translateToLocalFormatted(getUnlocalizedName() + ".tank", tier.tankShanks()));
    }
}
