package craftsmansvillage.farmer.block;

import java.util.List;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.GuiHandler;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Metadata: Bits 0 und 1 = Richtung der Vorderseite (siehe {@link Direction}), sie zeigt beim Platzieren zum Spieler;
 * Bits 2 und 3 = Ausbaustufe des Felds (siehe {@link FieldTier}), sie faerbt den Rand.
 */
public class BlockFarmersBox extends BlockContainer {

    @SideOnly(Side.CLIENT)
    private IIcon[] front, side, top;

    public BlockFarmersBox() {
        super(Material.wood);
        setBlockName(CraftsmansVillageFarmer.MODID + ".farmers_box");
        setBlockTextureName(CraftsmansVillageFarmer.MODID + ":farmers_box");
        setHardness(2.0F);
        setResistance(5.0F);
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
        setCreativeTab(CreativeTabs.tabDecorations);
    }

    /** Richtung der Vorderseite. */
    public static int direction(int meta) {
        return meta & 3;
    }

    public static FieldTier tier(int meta) {
        return FieldTier.byIndex(meta >> 2 & 3);
    }

    public static int withTier(int meta, FieldTier tier) {
        return direction(meta) | tier.ordinal() << 2;
    }

    /** Die Ausbaustufe bleibt beim Abbauen erhalten. */
    @Override
    public int damageDropped(int meta) {
        return withTier(0, tier(meta));
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (FieldTier tier : FieldTier.values()) list.add(new ItemStack(item, 1, withTier(0, tier)));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileFarmersBox();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int look = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        FieldTier tier = tier(world.getBlockMetadata(x, y, z));
        world.setBlockMetadataWithNotify(x, y, z, withTier(Direction.rotateOpposite[look], tier), 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) return false;
        if (!world.isRemote) player.openGui(CraftsmansVillageFarmer.instance, GuiHandler.FARMERS_BOX, world, x, y, z);
        return true;
    }

    /**
     * Der Inhalt faellt heraus; der Dorfbewohner bleibt als gewoehnlicher Dorfbewohner stehen.
     */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!world.isRemote && te instanceof TileFarmersBox) {
            TileFarmersBox box = (TileFarmersBox) te;
            for (int i = 0; i < box.getSizeInventory(); i++) {
                ItemStack s = box.getStackInSlotOnClosing(i);
                if (s != null) dropBlockAsItem(world, x, y, z, s);
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        FieldTier[] tiers = FieldTier.values();
        front = new IIcon[tiers.length];
        side = new IIcon[tiers.length];
        top = new IIcon[tiers.length];
        for (int i = 0; i < tiers.length; i++) {
            String suffix = tiers[i] == FieldTier.BASE ? ""
                : "_" + tiers[i].name()
                    .toLowerCase(Locale.ROOT);
            front[i] = register.registerIcon(getTextureName() + "_front" + suffix);
            side[i] = register.registerIcon(getTextureName() + "_side" + suffix);
            top[i] = register.registerIcon(getTextureName() + "_top" + suffix);
        }
        blockIcon = side[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int face, int meta) {
        int tier = tier(meta).ordinal();
        if (face == 1) return top[tier];
        return face == Direction.directionToFacing[direction(meta)] ? front[tier] : side[tier];
    }
}
