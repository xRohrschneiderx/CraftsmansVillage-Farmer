package craftsmansvillage.farmer.block;

import java.util.Random;

import net.minecraft.block.BlockOre;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

import craftsmansvillage.farmer.CraftsmansVillageFarmer;

/** Edelsteinerz mit denselben Werten wie Diamanterz; das Glueck auf der Spitzhacke wirkt ueber {@link BlockOre}. */
public class BlockGemOre extends BlockOre {

    private static final int IRON_PICKAXE = 2, MIN_XP = 3, MAX_XP = 7;

    private final Item gem;
    private final Random xp = new Random();

    public BlockGemOre(String name, Item gem) {
        this.gem = gem;
        setBlockName(CraftsmansVillageFarmer.MODID + "." + name);
        setBlockTextureName(CraftsmansVillageFarmer.MODID + ":" + name);
        setHardness(3F);
        setResistance(5F);
        setStepSound(soundTypePiston);
        setHarvestLevel("pickaxe", IRON_PICKAXE);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return gem;
    }

    @Override
    public int getExpDrop(IBlockAccess world, int meta, int fortune) {
        return MathHelper.getRandomIntegerInRange(xp, MIN_XP, MAX_XP);
    }
}
