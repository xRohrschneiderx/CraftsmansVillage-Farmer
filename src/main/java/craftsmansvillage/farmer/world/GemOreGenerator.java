package craftsmansvillage.farmer.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;

import cpw.mods.fml.common.IWorldGenerator;

/**
 * Verteilt ein Erz in einer Dimension so haeufig wie Vanilla das Diamanterz. Nether und End bestehen zum grossen Teil
 * aus Luft, deshalb sucht es erst eine Stelle im Gestein.
 */
public class GemOreGenerator implements IWorldGenerator {

    public static final int NETHER = -1, END = 1;

    private static final int VEIN_SIZE = 7, CHUNK = 16, TRIES = 40;
    /**
     * In 3 von 5 Chunks entsteht eine Ader. Diamant hat zwar eine je Chunk, verliert am Grundgestein aber so viele
     * Bloecke,
     * dass im Schnitt nur etwa 3 uebrig bleiben; hier sind es 5 je Ader.
     */
    private static final int CHUNKS_WITH_VEIN = 3, OF_CHUNKS = 5;
    /** {@link WorldGenMinable} legt die Ader um so viel versetzt an, damit sie in geladenen Chunks bleibt. */
    private static final int VEIN_OFFSET = 8;

    private final int dimension, minY, maxY;
    private final Block stone;
    private final WorldGenerator vein;

    public GemOreGenerator(Block ore, Block stone, int dimension, int minY, int maxY) {
        this.dimension = dimension;
        this.stone = stone;
        this.minY = minY;
        this.maxY = maxY;
        vein = new WorldGenMinable(ore, VEIN_SIZE, stone);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (world.provider.dimensionId != dimension) return;
        if (random.nextInt(OF_CHUNKS) >= CHUNKS_WITH_VEIN) return;
        for (int i = 0; i < TRIES; i++) {
            int x = chunkX * CHUNK + random.nextInt(CHUNK), z = chunkZ * CHUNK + random.nextInt(CHUNK);
            int y = minY + random.nextInt(maxY - minY);
            if (world.getBlock(x + VEIN_OFFSET, y, z + VEIN_OFFSET) != stone) continue;
            vein.generate(world, random, x, y, z);
            return;
        }
    }
}
