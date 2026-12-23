package craftsmansvillage.farmer.compat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Pflanzen anderer Mods mit eigenen Wachstumsstufen. Die Klassen werden nur ueber ihren Namen gesucht, keine der Mods
 * ist noetig. Nach der Ernte wachsen sie wie bei der Ernte von Hand weiter; ein Saatgut bleibt dafuer im Boden.
 */
final class ModPlants {

    private ModPlants() {}

    /**
     * Vor {@link FieldCrops} eintragen: Der Zaubersamen aus Thaumic Tinkerer sieht sonst wie gewoehnlicher Weizen aus.
     */
    static List<ICropHandler> create() {
        List<ICropHandler> result = new ArrayList<>();
        Plant[] plants = { new NaturaCrop(), new NaturaBush("BerryBush", "berryItem"),
            new NaturaBush("NetherBerryBush", "netherBerryItem"), new WitcheryCrop(), new SweetBerryBush(),
            new CaveVines(), new IgnisFruit(), new ThaumicBasesPlant(), new Briar(), new InfusedGrain(), new ManaPod(),
            new Lily() };
        for (Plant plant : plants) if (plant.type != null) result.add(plant);
        return result;
    }

    /** Gemeinsamer Ablauf: Ertrag einlagern, dann auf die Stufe nach der Ernte zuruecksetzen. */
    private abstract static class Plant implements ICropHandler {

        final Class<?> type;

        Plant(String className) {
            type = find(className);
        }

        abstract boolean isRipe(World world, Block block, int x, int y, int z, int meta) throws Exception;

        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) throws Exception {
            List<ItemStack> drops = block.getDrops(world, x, y, z, meta, 0);
            FieldCrops.takeSeed(world, block, x, y, z, drops);
            return drops;
        }

        void reset(World world, Block block, int x, int y, int z, int meta) throws Exception {
            setStage(world, block, x, y, z, 0);
        }

        @Override
        public final boolean isRipe(World world, Block block, int x, int y, int z) {
            if (broken || !type.isInstance(block)) return false;
            try {
                return isRipe(world, block, x, y, z, world.getBlockMetadata(x, y, z));
            } catch (Exception e) {
                return failed(block, e);
            }
        }

        @Override
        public final boolean harvest(World world, Block block, int x, int y, int z, TileFarmersBox box) {
            // Manche Mods veraendern beim Auswuerfeln schon die Umgebung, deshalb zuerst nach Platz sehen
            if (!box.hasFreeSlot()) return false;
            try {
                int meta = world.getBlockMetadata(x, y, z);
                List<ItemStack> drops = drops(world, block, x, y, z, meta);
                reset(world, block, x, y, z, meta);
                box.storeOrDrop(drops, x, y, z);
            } catch (Exception e) {
                failed(block, e);
            }
            return true;
        }

        private boolean broken;

        /** Unbekannte Version der Mod: einmal melden und diese Pflanzen danach in Ruhe lassen. */
        private boolean failed(Block block, Exception e) {
            if (!broken) CraftsmansVillageFarmer.LOG.warn("Cannot harvest " + block.getUnlocalizedName(), e);
            broken = true;
            return false;
        }
    }

    /** Gerste (Stufen 0 bis 3) und Baumwolle (4 bis 8, waechst nach dem Pfluecken ab 6 weiter). */
    private static class NaturaCrop extends Plant {

        private static final int BARLEY_RIPE = 3, COTTON_RIPE = 8, COTTON_PICKED = 6;

        NaturaCrop() {
            super("mods.natura.blocks.crops.CropBlock");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta == BARLEY_RIPE || meta == COTTON_RIPE;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) throws Exception {
            if (meta == BARLEY_RIPE) return super.drops(world, block, x, y, z, meta);
            Item cotton = block.getItemDropped(meta, world.rand, 0);
            return Collections.singletonList(new ItemStack(cotton, 1, block.damageDropped(meta)));
        }

        @Override
        void reset(World world, Block block, int x, int y, int z, int meta) {
            setStage(world, block, x, y, z, meta == BARLEY_RIPE ? 0 : COTTON_PICKED);
        }
    }

    /** Beerenbuesche: Ab 12 haengen Beeren daran, die unteren beiden Bits sind die Sorte. */
    private static class NaturaBush extends Plant {

        private static final int RIPE = 12, STAGE = 4;
        private final String berryField;

        NaturaBush(String className, String berryField) {
            super("mods.natura.blocks.crops." + className);
            this.berryField = berryField;
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta >= RIPE;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) throws Exception {
            Item berry = (Item) Class.forName("mods.natura.common.NContent")
                .getField(berryField)
                .get(null);
            return Collections.singletonList(new ItemStack(berry, 1, meta - RIPE));
        }

        @Override
        void reset(World world, Block block, int x, int y, int z, int meta) {
            setStage(world, block, x, y, z, meta - STAGE);
        }
    }

    private static class WitcheryCrop extends Plant {

        WitcheryCrop() {
            super("com.emoniph.witchery.blocks.BlockWitchCrop");
        }

        /** Alraunen bleiben stehen: Beim Ernten springt meist ein feindliches Wesen heraus. */
        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) throws Exception {
            if (meta == 0) return false;
            int ripe = (Integer) type.getMethod("getNumGrowthStages")
                .invoke(block);
            return meta >= ripe && !"witchery:mandrake".equals(Block.blockRegistry.getNameForObject(block));
        }
    }

    /** Suessbeeren aus Et Futurum Requiem. */
    private static class SweetBerryBush extends Plant {

        private static final int RIPE = 3, PICKED = 1;

        SweetBerryBush() {
            super("ganymedes01.etfuturum.blocks.BlockBerryBush");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta >= RIPE;
        }

        @Override
        void reset(World world, Block block, int x, int y, int z, int meta) {
            setStage(world, block, x, y, z, PICKED);
        }
    }

    /** Leuchtbeeren aus Et Futurum Requiem. */
    private static class CaveVines extends Plant {

        CaveVines() {
            super("ganymedes01.etfuturum.blocks.BaseCaveVines");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta == 1;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) {
            return Collections.singletonList(new ItemStack(block.getItemDropped(meta, world.rand, 0)));
        }
    }

    /** Haengende Frucht aus Fether. */
    private static class IgnisFruit extends Plant {

        private static final int RIPE = 2;

        IgnisFruit() {
            super("glowredman.fether.blocks.BlockIgnisFruit");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta >= RIPE;
        }
    }

    private static class ThaumicBasesPlant extends Plant {

        private final Class<?> ashroom = find("tb.common.block.BlockAshroom");

        ThaumicBasesPlant() {
            super("tb.common.block.BlockTBPlant");
        }

        /** Der Ashroom gibt nur dem Spieler etwas, der ihn abbaut, naemlich Aspekte. */
        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) throws Exception {
            if (meta == 0 || ashroom != null && ashroom.isInstance(block)) return false;
            return meta >= type.getField("growthStages")
                .getInt(block) - 1;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) throws Exception {
            List<ItemStack> drops = block.getDrops(world, x, y, z, meta, 0);
            ItemStack seed = (ItemStack) type.getField("dropSeed")
                .get(block);
            for (int i = 0; seed != null && i < drops.size(); i++) {
                if (!drops.get(i)
                    .isItemEqual(seed)) continue;
                takeOne(drops, i);
                break;
            }
            return drops;
        }
    }

    /** Zwei Bloecke hoher Strauch aus Thaumic Bases; geerntet wird am unteren, die obere Haelfte zaehlt ab 8. */
    private static class Briar extends Plant {

        private static final int TOP = 8;

        Briar() {
            super("tb.common.block.BlockBriar");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) throws Exception {
            if (meta >= TOP || world.getBlock(x, y + 1, z) != block) return false;
            int ripe = type.getField("growthStages")
                .getInt(block) - 1;
            return meta >= ripe && world.getBlockMetadata(x, y + 1, z) >= ripe + TOP;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) {
            return block.getDrops(world, x, y, z, world.getBlockMetadata(x, y + 1, z), 0);
        }

        @Override
        void reset(World world, Block block, int x, int y, int z, int meta) {
            setStage(world, block, x, y, z, 0);
            setStage(world, block, x, y + 1, z, TOP);
        }
    }

    /** Zaubersamen aus Thaumic Tinkerer. Gekreuzte Samen mit neuem Aspekt landen immer im Lager. */
    private static class InfusedGrain extends Plant {

        private static final int RIPE = 7;

        InfusedGrain() {
            super("thaumic.tinkerer.common.block.BlockInfusedGrain");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta >= RIPE;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) throws Exception {
            List<ItemStack> drops = block.getDrops(world, x, y, z, meta, 0);
            Class<?> seeds = Class.forName("thaumic.tinkerer.common.item.ItemInfusedSeeds");
            Object planted = type
                .getMethod("getAspect", net.minecraft.world.IBlockAccess.class, int.class, int.class, int.class)
                .invoke(null, world, x, y, z);
            for (int i = 0; i < drops.size(); i++) {
                if (!seeds.isInstance(
                    drops.get(i)
                        .getItem()))
                    continue;
                Object aspect = seeds.getMethod("getAspect", ItemStack.class)
                    .invoke(null, drops.get(i));
                if (aspect == planted) takeOne(drops, i);
                break;
            }
            return drops;
        }
    }

    /** Manabohnen aus Thaumcraft; die Bohne ist zugleich das Saatgut, der Aspekt bleibt in der Pflanze. */
    private static class ManaPod extends Plant {

        private static final int RIPE = 7;

        ManaPod() {
            super("thaumcraft.common.blocks.BlockManaPod");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) {
            return meta >= RIPE;
        }

        @Override
        List<ItemStack> drops(World world, Block block, int x, int y, int z, int meta) {
            List<ItemStack> drops = block.getDrops(world, x, y, z, meta, 0);
            if (!drops.isEmpty()) takeOne(drops, 0);
            return drops;
        }
    }

    /** Lilien aus Project Red; Farbe und Wachstum stehen im TileEntity. */
    private static class Lily extends Plant {

        private static final int RIPE = 7;

        Lily() {
            super("mrtjp.projectred.exploration.BlockLily");
        }

        @Override
        boolean isRipe(World world, Block block, int x, int y, int z, int meta) throws Exception {
            Object tile = world.getTileEntity(x, y, z);
            return tile != null && (Integer) tile.getClass()
                .getMethod("growth")
                .invoke(tile) >= RIPE;
        }

        @Override
        void reset(World world, Block block, int x, int y, int z, int meta) throws Exception {
            Object tile = world.getTileEntity(x, y, z);
            tile.getClass()
                .getMethod("setGrowth", int.class)
                .invoke(tile, 0);
            tile.getClass()
                .getMethod("sendPhaseUpdate")
                .invoke(tile);
            world.markTileEntityChunkModified(x, y, z, world.getTileEntity(x, y, z));
        }
    }

    private static void setStage(World world, Block block, int x, int y, int z, int meta) {
        int light = block.getLightValue(world, x, y, z);
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
        if (block.getLightValue(world, x, y, z) != light) world.func_147451_t(x, y, z);
    }

    static void takeOne(List<ItemStack> drops, int index) {
        if (--drops.get(index).stackSize <= 0) drops.remove(index);
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name, false, ModPlants.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }
}
