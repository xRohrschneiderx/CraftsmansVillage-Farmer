package craftsmansvillage.farmer.compat;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Eine Art von Pflanzen, die der Dorfbewohner ernten kann. Nur auf dem Server benutzen. */
public interface ICropHandler {

    /** block steht an dieser Stelle; so muss ihn nicht jede Pflanzenart erneut nachschlagen. */
    boolean isRipe(World world, Block block, int x, int y, int z);

    /** Erntet eine reife Pflanze ins Lager; false und keine Aenderung, wenn dort kein Platz ist. */
    boolean harvest(World world, Block block, int x, int y, int z, TileFarmersBox box);
}
