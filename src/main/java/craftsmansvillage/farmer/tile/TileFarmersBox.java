package craftsmansvillage.farmer.tile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import com.bettertrading.trade.TraderCapture;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.ai.EntityAIHarvest;
import craftsmansvillage.farmer.block.BlockFarmersBox;
import craftsmansvillage.farmer.compat.CropHandlers;
import craftsmansvillage.farmer.item.ItemFieldUpgrade;

/**
 * FarmersBox: Ein volles Gefaess im Eingang setzt einen Dorfbewohner im Feld neben der Box aus, ein leeres holt den
 * letzten zurueck.
 * Sie ernten in der Grundform 11x11 Bloecke, zuerst hinter der Box, die Ernte landet im Lager der Box. Upgrades
 * vergroessern das Feld und den Essenstank und erlauben mehr Dorfbewohner, siehe {@link FieldTier}.
 */
public class TileFarmersBox extends TileEntity implements ISidedInventory {

    public static final int IN = 0, OUT = 1, STORAGE = 2, STORAGE_SIZE = 27, FOOD = STORAGE + STORAGE_SIZE,
        UPGRADE = FOOD + 1, SIZE = UPGRADE + 1;

    /** Der Essenstank zaehlt in Viertelkeulen, jede Ernte kostet eine. */
    public static final int FOOD_PER_SHANK = 4, HARVEST_COST = 1;

    /** Hoehe des Felds unter und ueber der Box. */
    public static final int BELOW = 4, ABOVE = 16;

    /** Anzeige im Fenster; der Sprachschluessel ist status.name in Kleinbuchstaben. */
    public enum Status {
        EMPTY,
        NO_SPACE,
        ABSENT,
        HUNGRY,
        FULL,
        WORKING,
        WAITING
    }

    private static final String WORKER_MOST = "workerMost", WORKER_LEAST = "workerLeast";
    private static final int INPUT_INTERVAL = 10, CHECK_INTERVAL = 20;
    /** Bei vollem Lager wird erst wieder geerntet, wenn etwas entnommen wurde, spaetestens nach dieser Zeit. */
    private static final int FULL_RETRY_TICKS = 1200;
    /** So lange darf ein Dorfbewohner bei geladenem Feld fehlen, bevor sein Platz wieder frei ist. */
    private static final int MISSING_TICKS = 200;

    /** Fuer Trichter und Rohre: Lager und Essen. */
    private static final int[] AUTOMATION_SLOTS = new int[STORAGE_SIZE + 1];
    static {
        for (int i = 0; i < AUTOMATION_SLOTS.length; i++) AUTOMATION_SLOTS[i] = STORAGE + i;
    }

    /** Kantenlaengen der Stufen 0 bis 3 bis Version 1.1. */
    private static final int[] OLD_SIZES = { 11, 14, 17, 21 };

    /** Ein angestellter Dorfbewohner; entity ist null, solange er nicht geladen ist. */
    private static final class Worker {

        final UUID id;
        EntityVillager entity;
        int missing;
        boolean working, sitting;

        Worker(UUID id) {
            this.id = id;
        }
    }

    private final ItemStack[] slots = new ItemStack[SIZE];
    /** Zaun, den fruehere Versionen um das Feld gezogen haben (je x, y, z); wird einmalig abgebaut. */
    private int[] oldFence = new int[0];
    /** Vom Spieler gewaehlte Lage des Felds, siehe {@link #fieldOffset()}; null = noch nie verschoben. */
    private int[] movedOffset;
    /** In der Reihenfolge, in der sie eingesetzt wurden. */
    private final List<Worker> workers = new ArrayList<>();
    private FieldTier tier = FieldTier.BASE;
    private int ticks, food;
    private boolean full, noSpace, areaShown;
    private int fullSince;
    /** Hoehe des Pausenplatzes relativ zur Box, siehe {@link PicnicSpot}. */
    private int picnicHeight = PicnicSpot.NONE;
    /**
     * Je Dorfbewohner die Nummer des Wesens (-1 = nicht geladen) und ob er sitzt; auf dem Client aus dem letzten Paket.
     */
    private int[] crew = new int[0];
    private int sentPicnicHeight = PicnicSpot.NONE;

    /** Nur Client: zu welcher Box ein Dorfbewohner gehoert, nach der Nummer des Wesens. */
    private static final Map<Integer, TileFarmersBox> CREW_BOXES = new HashMap<>();

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        ticks++;
        if (oldFence.length > 0) removeOldFence();
        if (getBlockMetadata() > 3) convertOldTier();
        tickWorkers();
        if (ticks % CHECK_INTERVAL == 0) {
            picnicHeight = workers.isEmpty() ? PicnicSpot.NONE : PicnicSpot.find(this, picnicHeight);
        }
        if (ticks % INPUT_INTERVAL == 0) {
            processInput();
            processUpgrade();
            // Alles auf einmal, damit der Platz fuer die naechste Lieferung aus Rohren frei wird
            while (eat());
        }
        syncCrew();
    }

    public Status getStatus() {
        if (noSpace) return Status.NO_SPACE;
        if (workers.isEmpty()) return Status.EMPTY;
        boolean present = false, working = false;
        for (Worker w : workers) {
            present |= w.entity != null;
            working |= w.entity != null && w.working;
        }
        if (!present) return Status.ABSENT;
        if (food < HARVEST_COST) return Status.HUNGRY;
        return full ? Status.FULL : working ? Status.WORKING : Status.WAITING;
    }

    // ------------------------------------------------------------ Feld

    /** Seite der Box (siehe {@link Direction}), an der die Dorfbewohner warten: moeglichst hinten, immer im Feld. */
    private int homeSide() {
        int side = defaultSide();
        for (int i = 0; i < 4; i++) {
            int dir = side + i & 3;
            if (isInField(xCoord + Direction.offsetX[dir], zCoord + Direction.offsetZ[dir])) return dir;
        }
        return side;
    }

    /** Beim Platzieren liegt das Feld auf der Rueckseite. */
    private int defaultSide() {
        return Direction.rotateOpposite[BlockFarmersBox.direction(getBlockMetadata())];
    }

    /** Platz im Feld direkt neben der Box. */
    public int homeX() {
        return xCoord + Direction.offsetX[homeSide()];
    }

    public int homeZ() {
        return zCoord + Direction.offsetZ[homeSide()];
    }

    public boolean isInField(int x, int z) {
        int size = fieldSize(), dx = x - minX(), dz = z - minZ();
        return dx >= 0 && dx < size && dz >= 0 && dz < size;
    }

    public FieldTier getTier() {
        return tier;
    }

    public void setTier(FieldTier tier) {
        this.tier = tier;
        if (worldObj != null && !worldObj.isRemote) sync();
    }

    /** Boxen bis Version 1.1 trugen die Stufe in den Metadaten; Gold und Diamant waren damals etwas kleiner. */
    private void convertOldTier() {
        int old = getBlockMetadata() >> 2;
        FieldTier now = BlockFarmersBox.tier(getBlockMetadata());
        growOffset(OLD_SIZES[old], now.fieldSize);
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, BlockFarmersBox.direction(getBlockMetadata()), 3);
        setTier(now);
    }

    /** Kantenlaenge des Felds. */
    public int fieldSize() {
        return getTier().fieldSize;
    }

    /** Kleinste Feldkoordinate (x, z) relativ zur Box. */
    private int[] fieldOffset() {
        if (movedOffset != null) return movedOffset;
        int size = fieldSize(), dir = defaultSide();
        return new int[] { defaultOffset(size, Direction.offsetX[dir]), defaultOffset(size, Direction.offsetZ[dir]) };
    }

    private static int defaultOffset(int size, int side) {
        return side == 0 ? -(size / 2) : side > 0 ? 1 : -size;
    }

    /**
     * Lage des Felds nach einem Schritt in diese Richtung (siehe {@link Direction}) oder null, wenn er nicht geht.
     * Die Box muss danach im Feld liegen oder eine Aussenseite beruehren; nur ueber die Ecke reicht nicht.
     */
    private int[] offsetAfterMove(int dir) {
        int size = fieldSize(), touching = 0;
        int[] next = fieldOffset().clone();
        next[0] += Direction.offsetX[dir];
        next[1] += Direction.offsetZ[dir];
        for (int offset : next) {
            if (offset > 1 || offset < -size) return null;
            if (offset == 1 || offset == -size) touching++;
        }
        return touching > 1 ? null : next;
    }

    public boolean canMoveField(int dir) {
        return offsetAfterMove(dir) != null;
    }

    /** Server: verschiebt das Feld um einen Block und zeigt es dabei an. */
    public void moveField(int dir) {
        int[] next = offsetAfterMove(dir);
        if (next == null) return;
        movedOffset = next;
        areaShown = true;
        sync();
    }

    /** Baut das naechste Upgrade ein und verbraucht es. */
    private void processUpgrade() {
        FieldTier next = ItemFieldUpgrade.tierOf(slots[UPGRADE]);
        if (next == null || next != tier.next()) return;
        growOffset(fieldSize(), next.fieldSize);
        decrStackSize(UPGRADE, 1);
        areaShown = true;
        setTier(next);
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.anvil_use", 0.5F, 1.4F);
    }

    private void growOffset(int oldSize, int newSize) {
        if (movedOffset == null) return;
        for (int i = 0; i < 2; i++) movedOffset[i] = grownOffset(movedOffset[i], oldSize, newSize);
    }

    /** Das Feld waechst von der Box weg oder, wenn sie darin liegt, nach beiden Seiten; Altes bleibt immer darin. */
    private static int grownOffset(int offset, int oldSize, int newSize) {
        if (offset == 1) return 1;
        return offset == -oldSize ? -newSize : offset - (newSize - oldSize) / 2;
    }

    public int minX() {
        return xCoord + fieldOffset()[0];
    }

    public int minZ() {
        return zCoord + fieldOffset()[1];
    }

    public int minY() {
        return Math.max(0, yCoord - BELOW);
    }

    /** Ob die Geisterbloecke den Bereich anzeigen; auch auf dem Client aktuell. */
    public boolean isAreaShown() {
        return areaShown;
    }

    public void toggleArea() {
        areaShown = !areaShown;
        sync();
    }

    private void sync() {
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    private void removeOldFence() {
        for (int i = 0; i + 2 < oldFence.length; i += 3) {
            Block block = worldObj.getBlock(oldFence[i], oldFence[i + 1], oldFence[i + 2]);
            if (block == Blocks.fence || block == Blocks.fence_gate) {
                worldObj.setBlockToAir(oldFence[i], oldFence[i + 1], oldFence[i + 2]);
            }
        }
        oldFence = new int[0];
        markDirty();
    }

    public boolean isRipe(ChunkPosition p) {
        return worldObj.blockExists(p.chunkPosX, p.chunkPosY, p.chunkPosZ)
            && CropHandlers.isRipe(worldObj, p.chunkPosX, p.chunkPosY, p.chunkPosZ);
    }

    // ------------------------------------------------------------ Essen

    /** Tankinhalt in Viertelkeulen. */
    public int getFood() {
        return food;
    }

    /** Groesse des Tanks in Viertelkeulen. */
    public int maxFood() {
        return tier.tankShanks() * FOOD_PER_SHANK;
    }

    /** Naehrwert eines Stuecks in Viertelkeulen, 0 fuer alles andere. Zwei Hungerpunkte sind eine Keule. */
    private static int foodValue(ItemStack s) {
        if (s == null || !(s.getItem() instanceof ItemFood)) return 0;
        return ((ItemFood) s.getItem()).func_150905_g(s) * FOOD_PER_SHANK / 2;
    }

    /** Fuellt den Tank mit einem Stueck Essen, wenn es ganz hineinpasst. */
    private boolean eat() {
        ItemStack s = slots[FOOD];
        int value = foodValue(s);
        if (value <= 0 || food > 0 && food + value > maxFood()) return false;
        ItemStack rest = s.getItem() instanceof ItemSoup ? new ItemStack(Items.bowl)
            : s.getItem()
                .getContainerItem(s);
        food = Math.min(maxFood(), food + value);
        decrStackSize(FOOD, 1);
        if (rest != null) storeOrDrop(Collections.singletonList(rest), xCoord, yCoord + 1, zCoord);
        return true;
    }

    // ------------------------------------------------------------ Ernte

    /** Die reife Pflanze, die dem Dorfbewohner am naechsten ist und zu der noch kein anderer laeuft, oder null. */
    public ChunkPosition findRipe(EntityVillager from, Set<ChunkPosition> skipped) {
        if (food < HARVEST_COST || full && ticks - fullSince < FULL_RETRY_TICKS) return null;
        Set<ChunkPosition> taken = new HashSet<>(skipped);
        for (Worker w : workers) {
            EntityAIHarvest work = w.entity == null || w.entity == from ? null : workOf(w.entity);
            if (work != null && work.getTarget() != null) taken.add(work.getTarget());
        }
        ChunkPosition best = null;
        double bestDistance = Double.MAX_VALUE;
        int size = fieldSize(), x0 = minX(), z0 = minZ(), y1 = Math.min(worldObj.getHeight() - 1, yCoord + ABOVE);
        for (int x = x0; x < x0 + size; x++) {
            for (int z = z0; z < z0 + size; z++) {
                if (!worldObj.blockExists(x, yCoord, z)) continue;
                for (int y = minY(); y <= y1; y++) {
                    double distance = from.getDistanceSq(x + 0.5D, y, z + 0.5D);
                    if (distance >= bestDistance || !CropHandlers.isRipe(worldObj, x, y, z)) continue;
                    ChunkPosition pos = new ChunkPosition(x, y, z);
                    if (taken.contains(pos)) continue;
                    best = pos;
                    bestDistance = distance;
                }
            }
        }
        if (best == null) full = false;
        return best;
    }

    /** Erntet eine reife Pflanze ins Lager; false, wenn dort kein Platz oder der Tank leer ist. */
    public boolean harvest(ChunkPosition p) {
        int x = p.chunkPosX, y = p.chunkPosY, z = p.chunkPosZ;
        if (food < HARVEST_COST) return false;
        full = !CropHandlers.harvest(worldObj, x, y, z, this);
        if (full) {
            fullSince = ticks;
            return false;
        }
        food -= HARVEST_COST;
        markDirty();
        worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.grass", 0.6F, 1.2F);
        return true;
    }

    public boolean hasFreeSlot() {
        for (int i = STORAGE; i < STORAGE + STORAGE_SIZE; i++) if (slots[i] == null) return true;
        return false;
    }

    /** Lagert jeden Stapel ein; was nicht passt, faellt an der Stelle der Pflanze zu Boden. */
    public void storeOrDrop(List<ItemStack> drops, int x, int y, int z) {
        for (ItemStack s : drops) {
            if (s == null || s.getItem() == null || store(Collections.singletonList(s))) continue;
            worldObj.spawnEntityInWorld(new EntityItem(worldObj, x + 0.5D, y + 0.5D, z + 0.5D, s));
        }
    }

    /** Lagert alles oder nichts ein. */
    public boolean store(List<ItemStack> drops) {
        ItemStack[] result = new ItemStack[STORAGE_SIZE];
        for (int i = 0; i < STORAGE_SIZE; i++) result[i] = ItemStack.copyItemStack(slots[STORAGE + i]);
        for (ItemStack drop : drops) {
            if (drop == null || drop.getItem() == null) continue;
            int left = drop.stackSize;
            for (int pass = 0; pass < 2; pass++) { // erst vorhandene Stapel auffuellen, dann freie Plaetze
                for (int i = 0; i < STORAGE_SIZE && left > 0; i++) {
                    ItemStack s = result[i];
                    if (pass == 0 ? s == null || !sameItem(s, drop) : s != null) continue;
                    if (s == null) {
                        s = result[i] = drop.copy();
                        s.stackSize = 0;
                    }
                    int moved = Math.min(left, Math.max(0, s.getMaxStackSize() - s.stackSize));
                    s.stackSize += moved;
                    left -= moved;
                }
            }
            if (left > 0) return false;
        }
        System.arraycopy(result, 0, slots, STORAGE, STORAGE_SIZE);
        markDirty();
        return true;
    }

    private static boolean sameItem(ItemStack a, ItemStack b) {
        return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    // ------------------------------------------------------------ Dorfbewohner

    public boolean employs(EntityVillager v) {
        return workerFor(v) != null && worldObj.blockExists(xCoord, yCoord, zCoord)
            && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this;
    }

    private Worker workerFor(EntityVillager v) {
        for (Worker w : workers) if (w.entity == v) return w;
        return null;
    }

    public int getWorkerCount() {
        return workers.size();
    }

    /** Ob dieser Dorfbewohner gerade fuer irgendeine Box arbeitet. */
    public static boolean isEmployed(EntityVillager v) {
        EntityAIHarvest work = workOf(v);
        return work != null && work.shouldExecute();
    }

    private static EntityAIHarvest workOf(EntityVillager v) {
        for (Object o : v.tasks.taskEntries) {
            EntityAITaskEntry entry = (EntityAITaskEntry) o;
            if (entry.action instanceof EntityAIHarvest) return (EntityAIHarvest) entry.action;
        }
        return null;
    }

    public void setWorking(EntityVillager v, boolean working) {
        Worker w = workerFor(v);
        if (w != null) w.working = working;
    }

    // ------------------------------------------------------------ Pause

    /**
     * Der Pausenplatz oder null, wenn niemand angestellt oder vor der Box kein Platz ist; auch auf dem Client aktuell.
     */
    public PicnicSpot getPicnic() {
        return picnicHeight == PicnicSpot.NONE ? null : new PicnicSpot(this, picnicHeight);
    }

    /** Hocker dieses Dorfbewohners. */
    public int seatOf(EntityVillager v) {
        return workers.indexOf(workerFor(v));
    }

    public void setSitting(EntityVillager v, boolean sitting) {
        Worker w = workerFor(v);
        if (w != null) w.sitting = sitting;
    }

    /** Meldet den Clients, wer hier arbeitet und wer sitzt. */
    private void syncCrew() {
        int[] now = new int[workers.size() * 2];
        for (int i = 0; i < workers.size(); i++) {
            Worker w = workers.get(i);
            now[i * 2] = w.entity == null ? -1 : w.entity.getEntityId();
            now[i * 2 + 1] = w.entity != null && w.sitting ? 1 : 0;
        }
        if (sentPicnicHeight == picnicHeight && Arrays.equals(now, crew)) return;
        crew = now;
        sentPicnicHeight = picnicHeight;
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    /** Client: die Box, fuer die dieser Dorfbewohner arbeitet, oder null. */
    public static TileFarmersBox crewBoxOf(EntityVillager v) {
        TileFarmersBox box = CREW_BOXES.get(v.getEntityId());
        return box != null && !box.isInvalid() && box.worldObj == v.worldObj && box.crewIndex(v) >= 0 ? box : null;
    }

    /** Client: Platz in der Mannschaft und damit am Tisch, -1 fuer Fremde. */
    public int crewIndex(EntityVillager v) {
        for (int i = 0; i < crew.length; i += 2) if (crew[i] == v.getEntityId()) return i / 2;
        return -1;
    }

    /** Client: ob der Dorfbewohner auf diesem Platz gerade sitzt. */
    public boolean isSeated(int index) {
        return picnicHeight != PicnicSpot.NONE && crew[index * 2 + 1] == 1;
    }

    private void forgetCrew() {
        if (worldObj == null || !worldObj.isRemote) return;
        CREW_BOXES.values()
            .removeIf(box -> box == this || box.worldObj != worldObj);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        forgetCrew();
    }

    @Override
    public void onChunkUnload() {
        super.onChunkUnload();
        forgetCrew();
    }

    private void tickWorkers() {
        boolean check = ticks % CHECK_INTERVAL == 0;
        for (Iterator<Worker> i = workers.iterator(); i.hasNext();) {
            Worker w = i.next();
            boolean gone = w.entity != null && !w.entity.isEntityAlive(); // tot oder gefangen
            if (!gone) {
                // Entladene Wesen sind nicht tot, gehoeren aber nicht mehr zur Welt
                if (w.entity != null && worldObj.getEntityByID(w.entity.getEntityId()) != w.entity) w.entity = null;
                if (check && w.entity == null) w.entity = findVillager(w.id);
                if (check && w.entity != null) assignWork(w.entity);
                if (w.entity != null || !isFieldLoaded()) w.missing = 0;
                else gone = ++w.missing > MISSING_TICKS;
            }
            if (gone) {
                i.remove();
                markDirty();
            }
        }
    }

    private boolean isFieldLoaded() {
        int size = fieldSize(), x = minX(), z = minZ();
        return worldObj.checkChunksExist(x, yCoord, z, x + size - 1, yCoord, z + size - 1);
    }

    /** Stellt ihn auf den Platz im Feld neben der Box; false, wenn dort kein Platz ist. */
    public boolean putHome(EntityVillager v) {
        double x = v.posX, y = v.posY, z = v.posZ;
        for (int dy : new int[] { 0, 1, -1 }) {
            v.setPosition(homeX() + 0.5D, yCoord + dy, homeZ() + 0.5D);
            if (worldObj.getCollidingBoundingBoxes(v, v.boundingBox)
                .isEmpty() && !worldObj.isAnyLiquid(v.boundingBox)) return true;
        }
        v.setPosition(x, y, z);
        return false;
    }

    private EntityVillager findVillager(UUID id) {
        for (Object o : worldObj.loadedEntityList) {
            if (!(o instanceof EntityVillager)) continue;
            EntityVillager v = (EntityVillager) o;
            if (v.isEntityAlive() && v.getUniqueID()
                .equals(id)) return v;
        }
        return null;
    }

    /** Nach jedem Laden sind Wesen und Box neue Objekte, die Aufgabe muss dann neu vergeben werden. */
    private void assignWork(EntityVillager v) {
        EntityAIHarvest old = workOf(v);
        if (old != null && old.belongsTo(this)) return;
        if (old != null) v.tasks.removeTask(old);
        v.tasks.addTask(EntityAIHarvest.PRIORITY, new EntityAIHarvest(v, this));
    }

    private void hire(EntityVillager v) {
        Worker w = new Worker(v.getUniqueID());
        w.entity = v;
        workers.add(w);
        full = false;
        assignWork(v);
        markDirty();
    }

    /** Der zuletzt eingesetzte Dorfbewohner, der gerade geladen ist, oder null. */
    private Worker lastPresent() {
        for (int i = workers.size() - 1; i >= 0; i--) if (workers.get(i).entity != null) return workers.get(i);
        return null;
    }

    /** Volles Gefaess: Dorfbewohner aussetzen. Leeres Gefaess: zurueckholen. Ergebnis liegt im Ausgang. */
    private void processInput() {
        noSpace = false;
        ItemStack in = slots[IN];
        if (in == null || !isItemValidForSlot(IN, in)) return;
        if (TraderCapture.isFilled(in)) {
            ItemStack empty = TraderCapture.emptied(in);
            if (workers.size() >= tier.maxWorkers() || !fitsOutput(empty)) return;
            EntityVillager v = spawn(in);
            noSpace = v == null;
            if (noSpace) return;
            finish(empty);
            hire(v);
        } else {
            Worker last = lastPresent();
            if (last == null || slots[OUT] != null) return;
            ItemStack filled = TraderCapture.capture(in, last.entity);
            if (filled == null) return;
            finish(filled);
            workers.remove(last);
        }
    }

    /** Setzt ihn auf den ersten freien Platz im Feld neben der Box, sonst null. */
    private EntityVillager spawn(ItemStack filled) {
        int home = homeSide();
        EntityLiving e = TraderCapture.create(filled, worldObj, homeX() + 0.5D, yCoord, homeZ() + 0.5D, home * 90.0F);
        if (!(e instanceof EntityVillager)) return null;
        for (int i = 0; i < 4; i++) {
            int side = home + i & 3;
            for (int distance = 1; distance <= 3; distance++) {
                int x = xCoord + Direction.offsetX[side] * distance, z = zCoord + Direction.offsetZ[side] * distance;
                if (!isInField(x, z)) break;
                for (int dy : new int[] { 0, 1, -1 }) {
                    e.setLocationAndAngles(x + 0.5D, yCoord + dy, z + 0.5D, side * 90.0F, 0.0F);
                    if (worldObj.getCollidingBoundingBoxes(e, e.boundingBox)
                        .isEmpty() && !worldObj.isAnyLiquid(e.boundingBox)) {
                        return worldObj.spawnEntityInWorld(e) ? (EntityVillager) e : null;
                    }
                }
            }
        }
        return null;
    }

    private boolean fitsOutput(ItemStack s) {
        ItemStack out = slots[OUT];
        return out == null || sameItem(out, s) && out.stackSize < out.getMaxStackSize();
    }

    private void finish(ItemStack result) {
        decrStackSize(IN, 1);
        if (slots[OUT] == null) slots[OUT] = result;
        else slots[OUT].stackSize++;
        markDirty();
    }

    // ------------------------------------------------------------ Speichern

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        for (int i = 0; i < SIZE; i++) {
            if (slots[i] != null) tag.setTag("slot" + i, slots[i].writeToNBT(new NBTTagCompound()));
        }
        tag.setInteger("food", food);
        writeArea(tag);
        if (oldFence.length > 0) tag.setIntArray("fence", oldFence);
        NBTTagList list = new NBTTagList();
        for (Worker w : workers) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setLong(WORKER_MOST, w.id.getMostSignificantBits());
            entry.setLong(WORKER_LEAST, w.id.getLeastSignificantBits());
            list.appendTag(entry);
        }
        tag.setTag("workers", list);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int i = 0; i < SIZE; i++) slots[i] = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("slot" + i));
        food = tag.getInteger("food");
        readArea(tag);
        oldFence = tag.getIntArray("fence");
        workers.clear();
        NBTTagList list = tag.getTagList("workers", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) readWorker(list.getCompoundTagAt(i));
        // Bis Version 1.1 gab es nur einen, er stand direkt hier
        if (tag.hasKey(WORKER_MOST)) readWorker(tag);
    }

    private void readWorker(NBTTagCompound tag) {
        workers.add(new Worker(new UUID(tag.getLong(WORKER_MOST), tag.getLong(WORKER_LEAST))));
    }

    private void writeArea(NBTTagCompound tag) {
        tag.setInteger("tier", tier.id);
        tag.setBoolean("areaShown", areaShown);
        if (movedOffset != null) tag.setIntArray("fieldOffset", movedOffset);
    }

    private void readArea(NBTTagCompound tag) {
        tier = FieldTier.byId(tag.getInteger("tier"));
        areaShown = tag.getBoolean("areaShown");
        int[] offset = tag.getIntArray("fieldOffset");
        movedOffset = offset.length == 2 ? offset : null;
    }

    /** Der Client braucht Stufe, Lage und Anzeige des Felds, den Pausenplatz und die Dorfbewohner. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeArea(tag);
        tag.setInteger("picnic", picnicHeight);
        tag.setIntArray("crew", crew);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        FieldTier old = tier;
        NBTTagCompound tag = pkt.func_148857_g();
        readArea(tag);
        picnicHeight = tag.getInteger("picnic");
        crew = tag.getIntArray("crew");
        forgetCrew();
        for (int i = 0; i < crew.length; i += 2) CREW_BOXES.put(crew[i], this);
        // Der Rand traegt die Farbe der Stufe
        if (tier != old) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    /** Beim Drehen aendern sich nur die Metadaten, die Box bleibt dieselbe. */
    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return oldBlock != newBlock;
    }

    /** Der Tisch kommt im ersten Durchgang, die durchsichtigen Geisterbloecke im zweiten. */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1 ? areaShown : picnicHeight != PicnicSpot.NONE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        AxisAlignedBB bounds = super.getRenderBoundingBox();
        PicnicSpot picnic = getPicnic();
        if (picnic != null) {
            int px = picnic.tableX(), py = picnic.floorY(), pz = picnic.tableZ();
            bounds = bounds.func_111270_a(AxisAlignedBB.getBoundingBox(px - 1, py, pz - 1, px + 2, py + 2, pz + 2));
        }
        if (!areaShown) return bounds;
        int size = fieldSize(), x = minX(), z = minZ();
        return bounds
            .func_111270_a(AxisAlignedBB.getBoundingBox(x, yCoord - BELOW, z, x + size, yCoord + BELOW + 1, z + size));
    }

    // ------------------------------------------------------------ Inventar

    private static boolean isStorage(int slot) {
        return slot >= STORAGE && slot < STORAGE + STORAGE_SIZE;
    }

    @Override
    public int getSizeInventory() {
        return SIZE;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        return slots[i];
    }

    @Override
    public ItemStack decrStackSize(int i, int amount) {
        if (slots[i] == null) return null;
        ItemStack result = slots[i].splitStack(Math.min(amount, slots[i].stackSize));
        if (slots[i].stackSize <= 0) slots[i] = null;
        if (isStorage(i)) full = false;
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int i) {
        ItemStack s = slots[i];
        slots[i] = null;
        return s;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        slots[i] = s;
        if (isStorage(i)) full = false;
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "tile.craftsmansvillagefarmer.farmers_box.name";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer p) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && p.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    /** Eingang: leere Gefaesse und solche mit einem erwachsenen Dorfbewohner. Dazu Essen und das naechste Upgrade. */
    @Override
    public boolean isItemValidForSlot(int i, ItemStack s) {
        // Essen ohne Naehrwert wuerde den Platz fuer Trichter und Rohre verstopfen
        if (i == FOOD) return foodValue(s) > 0;
        if (i == UPGRADE) return ItemFieldUpgrade.tierOf(s) != null && ItemFieldUpgrade.tierOf(s) == tier.next();
        return i == IN && (TraderCapture.isUsableEmpty(s) || TraderCapture.holdsTrader(s) && holdsVillager(s));
    }

    private static boolean holdsVillager(ItemStack s) {
        Class<?> cls = (Class<?>) EntityList.stringToClassMapping.get(
            s.getTagCompound()
                .getString("id"));
        return cls != null && EntityVillager.class.isAssignableFrom(cls);
    }

    // Trichter und Rohre duerfen Essen einlegen und nur die Ernte entnehmen
    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return AUTOMATION_SLOTS;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack s, int side) {
        return slot == FOOD && isItemValidForSlot(slot, s);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack s, int side) {
        return isStorage(slot);
    }
}
