package craftsmansvillage.farmer.ai;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Arbeit des Dorfbewohners einer FarmersBox: zu reifen Pflanzen laufen, ernten, sonst im Feld neben der Box warten.
 * Laeuft, solange er dort angestellt ist, und verdraengt damit nur das Herumlaufen. Handel und Flucht vor Zombies
 * haben Vorrang (Prioritaet 1).
 */
public class EntityAIHarvest extends EntityAIBase {

    public static final int PRIORITY = 2;

    private static final double SPEED = 0.6D;
    /** Waagerechter Abstand, aus dem er pflueckt; die Hoehe ist egal. */
    private static final double REACH = 2.5D;
    private static final double HOME_DISTANCE = 1.5D;
    /** Die Strecke quer durch das groesste Feld (21x21) ist laenger als die Vanilla-Suchweite von 16. */
    private static final float PATH_RANGE = 34.0F;
    private static final int PICK_TICKS = 10, IDLE_TICKS = 60, FULL_TICKS = 100, PATH_TICKS = 20;
    /** So viele Wegsuchen je Pflanze, danach wird sie eine Weile uebersprungen. */
    private static final int MAX_PATHS = 6;
    private static final int FORGET_SKIPPED_TICKS = 1200;

    private final EntityVillager villager;
    private final TileFarmersBox box;
    private final Set<ChunkPosition> skipped = new HashSet<>();

    private ChunkPosition target;
    private int wait, pathWait, paths, skippedAge;

    public EntityAIHarvest(EntityVillager villager, TileFarmersBox box) {
        this.villager = villager;
        this.box = box;
        setMutexBits(1);
    }

    public boolean belongsTo(TileFarmersBox other) {
        return box == other;
    }

    @Override
    public boolean shouldExecute() {
        return box.employs(villager);
    }

    /** Er schleicht bei der Arbeit: Manche Pflanzen aus CropsNH verletzen sonst jeden, der hindurchlaeuft. */
    @Override
    public void startExecuting() {
        villager.setSneaking(true);
        setTarget(null);
    }

    @Override
    public void resetTask() {
        villager.setSneaking(false);
        setTarget(null);
    }

    private void setTarget(ChunkPosition pos) {
        target = pos;
        paths = 0;
        pathWait = 0;
        villager.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void updateTask() {
        if (++skippedAge >= FORGET_SKIPPED_TICKS) {
            skippedAge = 0;
            skipped.clear();
        }
        if (pathWait > 0) pathWait--;
        if (wait > 0) wait--;

        if (target != null && !box.isRipe(target)) setTarget(null);
        if (target == null && wait == 0) {
            setTarget(box.findRipe(villager, skipped));
            if (target == null) wait = IDLE_TICKS;
        }
        if (target == null) {
            goHome();
            return;
        }

        box.setWorking(true);
        double x = target.chunkPosX + 0.5D, z = target.chunkPosZ + 0.5D;
        villager.getLookHelper()
            .setLookPosition(x, target.chunkPosY + 0.5D, z, 10.0F, villager.getVerticalFaceSpeed());
        if (isNear(x, z, REACH)) {
            villager.getNavigator()
                .clearPathEntity();
            if (wait > 0) return;
            boolean harvested = box.harvest(target);
            setTarget(null);
            wait = harvested ? PICK_TICKS : FULL_TICKS;
        } else if (villager.getNavigator()
            .noPath() && pathWait == 0) {
                if (paths++ >= MAX_PATHS) {
                    skipped.add(target);
                    setTarget(null);
                } else walkTo(target.chunkPosX, groundBelow(target), target.chunkPosZ);
            }
    }

    private void goHome() {
        box.setWorking(false);
        int x = box.homeX(), z = box.homeZ();
        if (isNear(x + 0.5D, z + 0.5D, HOME_DISTANCE) || pathWait > 0) return;
        if (villager.getNavigator()
            .noPath()) walkTo(x, box.yCoord, z);
    }

    private boolean isNear(double x, double z, double distance) {
        double dx = villager.posX - x, dz = villager.posZ - z;
        return dx * dx + dz * dz <= distance * distance;
    }

    private void walkTo(int x, int y, int z) {
        pathWait = PATH_TICKS;
        PathEntity path = villager.worldObj.getEntityPathToXYZ(villager, x, y, z, PATH_RANGE, true, false, true, true);
        if (path != null) villager.getNavigator()
            .setPath(path, SPEED);
    }

    /** Boden unter der Pflanze; Blaetter, Staemme und andere Fruechte zaehlen nicht als Boden. */
    private int groundBelow(ChunkPosition pos) {
        World w = villager.worldObj;
        int x = pos.chunkPosX, y = pos.chunkPosY, z = pos.chunkPosZ;
        while (y > box.minY()) {
            Block below = w.getBlock(x, y - 1, z);
            if (below.getMaterial()
                .blocksMovement() && !below.isLeaves(w, x, y - 1, z)
                && !below.isWood(w, x, y - 1, z)) break;
            y--;
        }
        return y;
    }
}
