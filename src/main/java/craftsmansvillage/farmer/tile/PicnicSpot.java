package craftsmansvillage.farmer.tile;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

import craftsmansvillage.farmer.block.BlockFarmersBox;

/**
 * Pausenplatz vor der Box: ein Tisch mit vier Hockern auf 3x3 Bloecken, einen Block Abstand zur Vorderseite. Er wird
 * nur gezeichnet und steht nicht als Block in der Welt, deshalb gibt es ihn nur auf freiem, ebenem Boden.
 */
public final class PicnicSpot {

    /** Hoehe relativ zur Box, wenn vor ihr kein Platz ist. */
    static final int NONE = 99;

    /** Abstand der Tischmitte von der Box; die Hocker stehen einen Block um den Tisch. */
    private static final int DISTANCE = 3, RADIUS = 1, HEIGHT = 2;
    /** Hocker in der Reihenfolge, in der sie besetzt werden: erst die Seiten, zuletzt der vor der Box. */
    private static final int[] SEATS = { 1, 3, 0, 2 };

    private final int x, y, z, front;

    PicnicSpot(TileFarmersBox box, int height) {
        front = BlockFarmersBox.direction(box.getBlockMetadata());
        x = box.xCoord + Direction.offsetX[front] * DISTANCE;
        y = box.yCoord + height;
        z = box.zCoord + Direction.offsetZ[front] * DISTANCE;
    }

    public int tableX() {
        return x;
    }

    public int floorY() {
        return y;
    }

    public int tableZ() {
        return z;
    }

    private int side(int seat) {
        return front + SEATS[seat] & 3;
    }

    public double seatX(int seat) {
        return x + 0.5D + Direction.offsetX[side(seat)];
    }

    public double seatZ(int seat) {
        return z + 0.5D + Direction.offsetZ[side(seat)];
    }

    /** Blickrichtung zum Tisch. */
    public float seatYaw(int seat) {
        return Direction.rotateOpposite[side(seat)] * 90.0F;
    }

    /** Passende Hoehe relativ zur Box oder {@link #NONE}; current behaelt Vorrang, damit der Tisch nicht springt. */
    static int find(TileFarmersBox box, int current) {
        World world = box.getWorldObj();
        int reach = 2 * DISTANCE + RADIUS + 1;
        if (!world.checkChunksExist(
            box.xCoord - reach,
            box.yCoord,
            box.zCoord - reach,
            box.xCoord + reach,
            box.yCoord,
            box.zCoord + reach)) return current;
        if (current != NONE && new PicnicSpot(box, current).isFree(world)) return current;
        for (int height : new int[] { 0, -1, 1 }) {
            PicnicSpot spot = new PicnicSpot(box, height);
            if (spot.isFree(world) && !spot.overlapsOther(box)) return height;
        }
        return NONE;
    }

    private boolean isFree(World world) {
        for (int i = x - RADIUS; i <= x + RADIUS; i++) {
            for (int k = z - RADIUS; k <= z + RADIUS; k++) {
                if (!World.doesBlockHaveSolidTopSurface(world, i, y - 1, k)) return false;
                for (int j = y; j < y + HEIGHT; j++) {
                    Block block = world.getBlock(i, j, k);
                    if (!block.isAir(world, i, j, k) && (!block.isReplaceable(world, i, j, k) || block.getMaterial()
                        .isLiquid())) return false;
                }
            }
        }
        return true;
    }

    /** Ob eine andere Box ihren Tisch schon in diesen Bereich gestellt hat. */
    private boolean overlapsOther(TileFarmersBox box) {
        World world = box.getWorldObj();
        for (int dir = 0; dir < 4; dir++) {
            for (int i = x - 2 * RADIUS; i <= x + 2 * RADIUS; i++) {
                for (int k = z - 2 * RADIUS; k <= z + 2 * RADIUS; k++) {
                    int bx = i - Direction.offsetX[dir] * DISTANCE, bz = k - Direction.offsetZ[dir] * DISTANCE;
                    for (int by = box.yCoord - 1; by <= box.yCoord + 1; by++) {
                        if (!(world.getBlock(bx, by, bz) instanceof BlockFarmersBox)) continue;
                        TileEntity te = world.getTileEntity(bx, by, bz);
                        if (te == box || !(te instanceof TileFarmersBox)) continue;
                        PicnicSpot other = ((TileFarmersBox) te).getPicnic();
                        if (other != null && other.x == i && other.z == k) return true;
                    }
                }
            }
        }
        return false;
    }
}
