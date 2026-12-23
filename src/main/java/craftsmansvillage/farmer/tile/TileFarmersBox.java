package craftsmansvillage.farmer.tile;

import java.util.Collections;
import java.util.List;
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
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import com.bettertrading.trade.TraderCapture;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.ai.EntityAIHarvest;
import craftsmansvillage.farmer.block.BlockFarmersBox;
import craftsmansvillage.farmer.compat.CropHandlers;
import craftsmansvillage.farmer.item.ItemFieldUpgrade;

/**
 * FarmersBox: Ein volles Gefaess im Eingang setzt den Dorfbewohner im Feld neben der Box aus, ein leeres holt ihn
 * zurueck.
 * Er erntet in der Grundform 11x11 Bloecke, zuerst hinter der Box, die Ernte landet im Lager der Box. Upgrades
 * vergroessern das Feld, die Stufe steht in den Metadaten des Blocks (siehe {@link BlockFarmersBox}).
 */
public class TileFarmersBox extends TileEntity implements ISidedInventory {

    public static final int IN = 0, OUT = 1, STORAGE = 2, STORAGE_SIZE = 27, FOOD = STORAGE + STORAGE_SIZE,
        UPGRADE = FOOD + 1, SIZE = UPGRADE + 1;

    /** Der Essenstank zaehlt in Viertelkeulen: Er fasst 100 Keulen, jede Ernte kostet eine Viertelkeule. */
    public static final int FOOD_PER_SHANK = 4, MAX_FOOD = 100 * FOOD_PER_SHANK, HARVEST_COST = 1;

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

    private static final int INPUT_INTERVAL = 10, CHECK_INTERVAL = 20;
    /** So lange darf er bei geladenem Feld fehlen, bevor die Box wieder als leer gilt. */
    private static final int MISSING_TICKS = 200;

    /** Fuer Trichter und Rohre: Lager und Essen. */
    private static final int[] AUTOMATION_SLOTS = new int[STORAGE_SIZE + 1];
    static {
        for (int i = 0; i < AUTOMATION_SLOTS.length; i++) AUTOMATION_SLOTS[i] = STORAGE + i;
    }

    private final ItemStack[] slots = new ItemStack[SIZE];
    /** Zaun, den fruehere Versionen um das Feld gezogen haben (je x, y, z); wird einmalig abgebaut. */
    private int[] oldFence = new int[0];
    /** Vom Spieler gewaehlte Lage des Felds, siehe {@link #fieldOffset()}; null = noch nie verschoben. */
    private int[] movedOffset;
    private UUID workerId;
    private EntityVillager worker;
    private int ticks, missing, food;
    private boolean working, full, noSpace, areaShown;

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        ticks++;
        if (oldFence.length > 0) removeOldFence();
        if (workerId != null) tickWorker();
        if (ticks % INPUT_INTERVAL == 0) {
            processInput();
            processUpgrade();
            // Alles auf einmal, damit der Platz fuer die naechste Lieferung aus Rohren frei wird
            while (eat());
        }
    }

    public Status getStatus() {
        if (workerId == null) return noSpace ? Status.NO_SPACE : Status.EMPTY;
        if (worker == null) return Status.ABSENT;
        if (food < HARVEST_COST) return Status.HUNGRY;
        return full ? Status.FULL : working ? Status.WORKING : Status.WAITING;
    }

    // ------------------------------------------------------------ Feld

    /** Seite der Box (siehe {@link Direction}), an der der Dorfbewohner wartet: moeglichst hinten, immer im Feld. */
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

    private boolean isInField(int x, int z) {
        int size = fieldSize(), dx = x - minX(), dz = z - minZ();
        return dx >= 0 && dx < size && dz >= 0 && dz < size;
    }

    public FieldTier getTier() {
        return BlockFarmersBox.tier(getBlockMetadata());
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
        FieldTier tier = ItemFieldUpgrade.tierOf(slots[UPGRADE]);
        if (tier == null || tier != getTier().next()) return;
        if (movedOffset != null) {
            for (int i = 0; i < 2; i++) movedOffset[i] = grownOffset(movedOffset[i], fieldSize(), tier.fieldSize);
        }
        decrStackSize(UPGRADE, 1);
        worldObj
            .setBlockMetadataWithNotify(xCoord, yCoord, zCoord, BlockFarmersBox.withTier(getBlockMetadata(), tier), 3);
        areaShown = true;
        sync();
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.anvil_use", 0.5F, 1.4F);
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

    /** Naehrwert eines Stuecks in Viertelkeulen, 0 fuer alles andere. Zwei Hungerpunkte sind eine Keule. */
    private static int foodValue(ItemStack s) {
        if (s == null || !(s.getItem() instanceof ItemFood)) return 0;
        return ((ItemFood) s.getItem()).func_150905_g(s) * FOOD_PER_SHANK / 2;
    }

    /** Fuellt den Tank mit einem Stueck Essen, wenn es ganz hineinpasst. */
    private boolean eat() {
        ItemStack s = slots[FOOD];
        int value = foodValue(s);
        if (value <= 0 || food > 0 && food + value > MAX_FOOD) return false;
        ItemStack rest = s.getItem() instanceof ItemSoup ? new ItemStack(Items.bowl)
            : s.getItem()
                .getContainerItem(s);
        food = Math.min(MAX_FOOD, food + value);
        decrStackSize(FOOD, 1);
        if (rest != null) storeOrDrop(Collections.singletonList(rest), xCoord, yCoord + 1, zCoord);
        return true;
    }

    // ------------------------------------------------------------ Ernte

    /** Die reife Pflanze, die dem Dorfbewohner am naechsten ist, oder null. */
    public ChunkPosition findRipe(EntityVillager from, Set<ChunkPosition> skipped) {
        if (food < HARVEST_COST) return null;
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
                    if (skipped.contains(pos)) continue;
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
        if (full) return false;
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
        return worker == v && worldObj.blockExists(xCoord, yCoord, zCoord)
            && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this;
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

    public void setWorking(boolean working) {
        this.working = working;
    }

    private void tickWorker() {
        if (worker != null && !worker.isEntityAlive()) { // tot oder gefangen
            setWorker(null);
            return;
        }
        // Entladene Wesen sind nicht tot, gehoeren aber nicht mehr zur Welt
        if (worker != null && worldObj.getEntityByID(worker.getEntityId()) != worker) worker = null;
        if (ticks % CHECK_INTERVAL == 0) {
            if (worker == null) worker = findWorker();
            if (worker != null) assignWork();
        }
        if (worker != null || !isFieldLoaded()) missing = 0;
        else if (++missing > MISSING_TICKS) setWorker(null);
    }

    private boolean isFieldLoaded() {
        int size = fieldSize(), x = minX(), z = minZ();
        return worldObj.checkChunksExist(x, yCoord, z, x + size - 1, yCoord, z + size - 1);
    }

    private EntityVillager findWorker() {
        for (Object o : worldObj.loadedEntityList) {
            if (!(o instanceof EntityVillager)) continue;
            EntityVillager v = (EntityVillager) o;
            if (v.isEntityAlive() && v.getUniqueID()
                .equals(workerId)) return v;
        }
        return null;
    }

    /** Nach jedem Laden sind Wesen und Box neue Objekte, die Aufgabe muss dann neu vergeben werden. */
    private void assignWork() {
        EntityAIHarvest old = workOf(worker);
        if (old != null && old.belongsTo(this)) return;
        if (old != null) worker.tasks.removeTask(old);
        worker.tasks.addTask(EntityAIHarvest.PRIORITY, new EntityAIHarvest(worker, this));
    }

    private void setWorker(EntityVillager v) {
        worker = v;
        workerId = v == null ? null : v.getUniqueID();
        missing = 0;
        working = full = false;
        if (v != null) assignWork();
        markDirty();
    }

    /** Volles Gefaess: Dorfbewohner aussetzen. Leeres Gefaess: zurueckholen. Ergebnis liegt im Ausgang. */
    private void processInput() {
        noSpace = false;
        ItemStack in = slots[IN];
        if (in == null || !isItemValidForSlot(IN, in)) return;
        if (TraderCapture.isFilled(in)) {
            ItemStack empty = TraderCapture.emptied(in);
            if (workerId != null || !fitsOutput(empty)) return;
            EntityVillager v = spawn(in);
            noSpace = v == null;
            if (noSpace) return;
            finish(empty);
            setWorker(v);
        } else {
            if (worker == null || slots[OUT] != null) return;
            ItemStack filled = TraderCapture.capture(in, worker);
            if (filled == null) return;
            finish(filled);
            setWorker(null);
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
        if (workerId != null) {
            tag.setLong("workerMost", workerId.getMostSignificantBits());
            tag.setLong("workerLeast", workerId.getLeastSignificantBits());
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int i = 0; i < SIZE; i++) slots[i] = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("slot" + i));
        food = tag.getInteger("food");
        readArea(tag);
        oldFence = tag.getIntArray("fence");
        workerId = tag.hasKey("workerMost") ? new UUID(tag.getLong("workerMost"), tag.getLong("workerLeast")) : null;
    }

    private void writeArea(NBTTagCompound tag) {
        tag.setBoolean("areaShown", areaShown);
        if (movedOffset != null) tag.setIntArray("fieldOffset", movedOffset);
    }

    private void readArea(NBTTagCompound tag) {
        areaShown = tag.getBoolean("areaShown");
        int[] offset = tag.getIntArray("fieldOffset");
        movedOffset = offset.length == 2 ? offset : null;
    }

    /** Der Client braucht nur Lage und Anzeige des Felds. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeArea(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readArea(pkt.func_148857_g());
    }

    /** Ein Upgrade aendert nur die Metadaten, die Box bleibt dieselbe. */
    @Override
    public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y,
        int z) {
        return oldBlock != newBlock;
    }

    /** Durchsichtiges wird erst im zweiten Durchgang gezeichnet. */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        if (!areaShown) return super.getRenderBoundingBox();
        int size = fieldSize(), x = minX(), z = minZ();
        return AxisAlignedBB.getBoundingBox(x, yCoord - BELOW, z, x + size, yCoord + BELOW + 1, z + size);
    }

    // ------------------------------------------------------------ Inventar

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
        if (i == UPGRADE) return ItemFieldUpgrade.tierOf(s) != null && ItemFieldUpgrade.tierOf(s) == getTier().next();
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
        return slot >= STORAGE && slot < STORAGE + STORAGE_SIZE;
    }
}
