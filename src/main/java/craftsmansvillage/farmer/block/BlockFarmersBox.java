package craftsmansvillage.farmer.block;

import java.util.ArrayList;
import java.util.List;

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
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.GuiHandler;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Metadata = Richtung der Vorderseite (siehe {@link Direction}), sie zeigt beim Platzieren zum Spieler. Die
 * Ausbaustufe steht im TileEntity und faerbt den Rand; bis Version 1.1 stand sie in den Bits 2 und 3.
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

    /** Stufe zu einem Schadenswert des Gegenstands. Dasselbe Format hatten die Metadaten bis Version 1.1. */
    public static FieldTier tier(int damage) {
        return FieldTier.byId(damage >> 2);
    }

    /** Schadenswert des Gegenstands. */
    public static int damage(FieldTier tier) {
        return tier.id << 2;
    }

    private static FieldTier tierAt(IBlockAccess world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileFarmersBox ? ((TileFarmersBox) te).getTier() : FieldTier.BASE;
    }

    /** Die Ausbaustufe bleibt beim Abbauen erhalten. */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this, 1, damage(tierAt(world, x, y, z))));
        return drops;
    }

    /** Fuer die mittlere Maustaste. */
    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return damage(tierAt(world, x, y, z));
    }

    /** Der Block muss stehen bleiben, bis {@link #harvestBlock} die Stufe fuer die Beute gelesen hat. */
    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (FieldTier tier : FieldTier.values()) list.add(new ItemStack(item, 1, damage(tier)));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileFarmersBox();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int look = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, Direction.rotateOpposite[look], 2);
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileFarmersBox) ((TileFarmersBox) te).setTier(tier(stack.getItemDamage()));
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) return false;
        if (!world.isRemote) player.openGui(CraftsmansVillageFarmer.instance, GuiHandler.FARMERS_BOX, world, x, y, z);
        return true;
    }

    /**
     * Der Inhalt faellt heraus; die Dorfbewohner bleiben als gewoehnliche Dorfbewohner stehen.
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
            String suffix = tiers[i] == FieldTier.BASE ? "" : "_" + tiers[i].key();
            front[i] = register.registerIcon(getTextureName() + "_front" + suffix);
            side[i] = register.registerIcon(getTextureName() + "_side" + suffix);
            top[i] = register.registerIcon(getTextureName() + "_top" + suffix);
        }
        blockIcon = side[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int face) {
        return icon(face, direction(world.getBlockMetadata(x, y, z)), tierAt(world, x, y, z));
    }

    /** Fuer den Gegenstand; meta ist hier sein Schadenswert. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int face, int meta) {
        return icon(face, direction(meta), tier(meta));
    }

    @SideOnly(Side.CLIENT)
    private IIcon icon(int face, int direction, FieldTier tier) {
        IIcon[] icons = face == 1 ? top : face == Direction.directionToFacing[direction] ? front : side;
        return icons[tier.ordinal()];
    }
}
