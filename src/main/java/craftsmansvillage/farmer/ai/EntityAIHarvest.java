package craftsmansvillage.farmer.ai;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import craftsmansvillage.farmer.tile.PicnicSpot;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Arbeit eines Dorfbewohners einer FarmersBox: zu reifen Pflanzen laufen, ernten, sonst am Tisch vor der Box
 * Pause machen (siehe {@link PicnicSpot}) oder, wenn dort kein Platz ist, im Feld neben der Box warten.
 * Laeuft, solange er dort angestellt ist, und verdraengt damit nur das Herumlaufen. Handel und Flucht vor Zombies
 * haben Vorrang (Prioritaet 1).
 */
public class EntityAIHarvest extends EntityAIBase {

    public static final int PRIORITY = 2;

    private static final double SPEED = 0.6D;
    /** Waagerechter Abstand, aus dem er pflueckt; die Hoehe ist egal. */
    private static final double REACH = 2.5D;
    private static final double HOME_DISTANCE = 1.5D;
    /** Die Strecke quer durch das groesste Feld (26x26) ist laenger als die Vanilla-Suchweite von 16. */
    private static final float PATH_RANGE = 42.0F;
    private static final int PICK_TICKS = 10, IDLE_TICKS = 60, FULL_TICKS = 100, PATH_TICKS = 20;
    /** So viele Wegsuchen je Pflanze, danach wird sie eine Weile uebersprungen. */
    private static final int MAX_PATHS = 6;
    private static final int FORGET_SKIPPED_TICKS = 1200;
    /** Aus diesem Abstand setzt er sich, und erst wenn ihn etwas weiter wegstoesst, steht er auf. */
    private static final double SIT_DISTANCE = 0.9D, PUSHED_DISTANCE = 2.0D;
    /** Nach so vielen Wegsuchen steigt er ueber die Box, falls ein Zaun das Feld vom Tisch trennt. */
    private static final int MAX_TABLE_PATHS = 3;

    private final EntityVillager villager;
    private final TileFarmersBox box;
    private final Set<ChunkPosition> skipped = new HashSet<>();

    private ChunkPosition target;
    private int wait, pathWait, paths, skippedAge;
    private int seatPaths;
    /** fromTable: Er kommt gerade vom Tisch und war noch nicht im Feld. */
    private boolean sitting, fromTable;

    public EntityAIHarvest(EntityVillager villager, TileFarmersBox box) {
        this.villager = villager;
        this.box = box;
        setMutexBits(1);
    }

    public boolean belongsTo(TileFarmersBox other) {
        return box == other;
    }

    /** Die Pflanze, zu der er gerade laeuft, oder null. */
    public ChunkPosition getTarget() {
        return target;
    }

    @Override
    public boolean shouldExecute() {
        return box.employs(villager);
    }

    /** Er schleicht bei der Arbeit: Manche Pflanzen aus CropsNH verletzen sonst jeden, der hindurchlaeuft. */
    @Override
    public void startExecuting() {
        villager.setSneaking(true);
        seatPaths = 0;
        setTarget(null);
    }

    @Override
    public void resetTask() {
        standUp();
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
            rest();
            return;
        }

        fromTable |= sitting;
        standUp();
        seatPaths = 0;
        if (box.isInField(MathHelper.floor_double(villager.posX), MathHelper.floor_double(villager.posZ)))
            fromTable = false;
        box.setWorking(villager, true);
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
                if (fromTable && paths >= MAX_TABLE_PATHS) {
                    fromTable = false;
                    paths = 0;
                    box.putHome(villager);
                } else if (paths++ >= MAX_PATHS) {
                    skipped.add(target);
                    setTarget(null);
                } else walkTo(target.chunkPosX, groundBelow(target), target.chunkPosZ);
            }
    }

    private void rest() {
        box.setWorking(villager, false);
        PicnicSpot picnic = box.getPicnic();
        int seat = box.seatOf(villager);
        if (picnic == null || seat < 0) {
            standUp();
            goHome();
            return;
        }
        double x = picnic.seatX(seat), y = picnic.floorY(), z = picnic.seatZ(seat);
        if (isNear(x, z, sitting ? PUSHED_DISTANCE : SIT_DISTANCE) && Math.abs(villager.posY - y) < 1.0D) {
            sit(x, y, z, picnic.seatYaw(seat));
            return;
        }
        standUp();
        if (seatPaths < MAX_TABLE_PATHS) {
            if (villager.getNavigator()
                .noPath() && pathWait == 0) {
                seatPaths++;
                walkTo(MathHelper.floor_double(x), picnic.floorY(), MathHelper.floor_double(z));
            }
        } else if (isHome()) sit(x, y, z, picnic.seatYaw(seat));
        else goHome();
    }

    private void sit(double x, double y, double z, float yaw) {
        if (!sitting) villager.getNavigator()
            .clearPathEntity();
        sitting = true;
        seatPaths = 0;
        box.setSitting(villager, true);
        villager.setPosition(x, y, z);
        villager.motionX = villager.motionY = villager.motionZ = 0.0D;
        villager.fallDistance = 0.0F;
        villager.rotationYaw = villager.renderYawOffset = yaw;
    }

    private void standUp() {
        sitting = false;
        box.setSitting(villager, false);
    }

    private boolean isHome() {
        return isNear(box.homeX() + 0.5D, box.homeZ() + 0.5D, HOME_DISTANCE);
    }

    private void goHome() {
        int x = box.homeX(), z = box.homeZ();
        if (isHome() || pathWait > 0) return;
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
