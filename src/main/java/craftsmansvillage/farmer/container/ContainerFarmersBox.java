package craftsmansvillage.farmer.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.tile.TileFarmersBox;
import craftsmansvillage.farmer.tile.TileFarmersBox.Status;

public class ContainerFarmersBox extends Container {

    public static final int IN_X = 8, OUT_X = 58, CAPTURE_Y = 22, FOOD_Y = 46, UPGRADE_X = 152, STORAGE_Y = 84,
        INV_Y = 152;

    /** Knopf-Nummern fuer {@link #enchantItem}; zu BUTTON_MOVE kommt die Richtung (0 bis 3) dazu. */
    public static final int BUTTON_AREA = 0, BUTTON_MOVE = 1;

    private static final int STATUS_ID = 0, FOOD_ID = 1, WORKERS_ID = 2;

    public final TileFarmersBox box;
    /** Auf dem Client der zuletzt vom Server gemeldete Zustand. */
    public Status status = Status.EMPTY;
    /** Tankinhalt in Viertelkeulen, ebenso vom Server gemeldet. */
    public int food;
    /** Zahl der angestellten Dorfbewohner, ebenso. */
    public int workers;

    public ContainerFarmersBox(EntityPlayer player, TileFarmersBox box) {
        this.box = box;
        addSlotToContainer(new BoxSlot(box, TileFarmersBox.IN, IN_X, CAPTURE_Y));
        addSlotToContainer(new BoxSlot(box, TileFarmersBox.OUT, OUT_X, CAPTURE_Y));
        for (int i = 0; i < TileFarmersBox.STORAGE_SIZE; i++) {
            addSlotToContainer(new BoxSlot(box, TileFarmersBox.STORAGE + i, 8 + i % 9 * 18, STORAGE_Y + i / 9 * 18));
        }
        addSlotToContainer(new BoxSlot(box, TileFarmersBox.FOOD, IN_X, FOOD_Y));
        addSlotToContainer(new BoxSlot(box, TileFarmersBox.UPGRADE, UPGRADE_X, FOOD_Y));
        for (int i = 0; i < 27; i++) {
            addSlotToContainer(new Slot(player.inventory, 9 + i, 8 + i % 9 * 18, INV_Y + i / 9 * 18));
        }
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player.inventory, i, 8 + i * 18, INV_Y + 58));
    }

    private static class BoxSlot extends Slot {

        BoxSlot(TileFarmersBox box, int index, int x, int y) {
            super(box, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack s) {
            return inventory.isItemValidForSlot(getSlotIndex(), s);
        }
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        status = box.getStatus();
        food = box.getFood();
        workers = box.getWorkerCount();
        crafter.sendProgressBarUpdate(this, STATUS_ID, status.ordinal());
        crafter.sendProgressBarUpdate(this, FOOD_ID, food);
        crafter.sendProgressBarUpdate(this, WORKERS_ID, workers);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        Status now = box.getStatus();
        if (now != status) send(STATUS_ID, now.ordinal());
        if (box.getFood() != food) send(FOOD_ID, box.getFood());
        if (box.getWorkerCount() != workers) send(WORKERS_ID, box.getWorkerCount());
        status = now;
        food = box.getFood();
        workers = box.getWorkerCount();
    }

    private void send(int id, int value) {
        for (Object c : crafters) ((ICrafting) c).sendProgressBarUpdate(this, id, value);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int value) {
        if (id == FOOD_ID) food = value;
        if (id == WORKERS_ID) workers = value;
        if (id == STATUS_ID && value >= 0 && value < Status.values().length) status = Status.values()[value];
    }

    /** Vanilla leitet Knopfdruecke aus Fenstern hierher; so braucht es kein eigenes Netzwerkpaket. */
    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (button < BUTTON_AREA || button >= BUTTON_MOVE + 4 || !canInteractWith(player)) return false;
        if (box.getWorldObj().isRemote) return true;
        if (button == BUTTON_AREA) box.toggleArea();
        else box.moveField(button - BUTTON_MOVE);
        return true;
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return box.isUseableByPlayer(p);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack(), copy = stack.copy();
        int boxSlots = TileFarmersBox.SIZE;
        if (index < boxSlots) {
            if (!mergeItemStack(stack, boxSlots, inventorySlots.size(), true)) return null;
        } else {
            int target = -1;
            for (int i : new int[] { TileFarmersBox.IN, TileFarmersBox.UPGRADE, TileFarmersBox.FOOD }) {
                if (target < 0 && box.isItemValidForSlot(i, stack)) target = i;
            }
            if (target < 0 || !mergeItemStack(stack, target, target + 1, false)) return null;
        }
        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        return copy;
    }
}
