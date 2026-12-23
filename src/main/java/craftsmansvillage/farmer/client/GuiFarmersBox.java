package craftsmansvillage.farmer.client;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.bettertrading.Config;
import com.bettertrading.client.GuiTheme;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.FieldTier;
import craftsmansvillage.farmer.block.ModBlocks;
import craftsmansvillage.farmer.container.ContainerFarmersBox;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Oben Ein-/Ausgang fuer Gefaesse und Zustand, darunter Essen und Ernte. Farben wie die Marktstand-Fenster. */
@SideOnly(Side.CLIENT)
public class GuiFarmersBox extends GuiContainer {

    private static final String KEY = "craftsmansvillagefarmer.farmers_box.";
    private static final int STATUS_X = 82;
    /** Zahl der Dorfbewohner ueber dem Pfeil zwischen Ein- und Ausgang. */
    private static final int WORKERS_X = 26, WORKERS_Y = 19, WORKERS_W = 31, WORKERS_H = 16;
    private static final int TANK_X = 34, TANK_Y = ContainerFarmersBox.FOOD_Y, TANK_W = 110, TANK_H = 16;
    private static final int AREA_X = 120, AREA_Y = 67, AREA_W = 48, AREA_H = 13;
    /** Pfeilknoepfe links neben dem Bereichsknopf, in dieser Reihenfolge. */
    private static final int LEFT = 0, UP = 1, DOWN = 2, RIGHT = 3;
    private static final int MOVE_X = 60, MOVE_STEP = 14, MOVE_SIZE = 13;
    private static final String[] MOVE_KEYS = { "move_left", "move_up", "move_down", "move_right" };
    private static final int TANK_FILL = 0xFFB5651D, TANK_SHINE = 0xFFD08A45;

    private final ContainerFarmersBox c;

    public GuiFarmersBox(ContainerFarmersBox container) {
        super(container);
        c = container;
        xSize = 176;
        ySize = 234;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mx, int my) {
        GuiTheme th = GuiTheme.get(Config.darkMode);
        int l = guiLeft, t = guiTop, r = l + xSize, b = t + ySize;
        drawRect(l, t, r, b, th.border);
        drawRect(l + 1, t + 1, r - 1, b - 1, th.panelLight);
        drawRect(l + 2, t + 2, r - 1, b - 1, th.panelDark);
        drawRect(l + 2, t + 2, r - 2, b - 2, th.panel);
        for (Object o : inventorySlots.inventorySlots) {
            Slot s = (Slot) o;
            int x = l + s.xDisplayPosition - 1, y = t + s.yDisplayPosition - 1;
            drawRect(x, y, x + 18, y + 18, th.slotDark);
            drawRect(x + 1, y + 1, x + 18, y + 18, th.slotLight);
            drawRect(x + 1, y + 1, x + 17, y + 17, th.slotFill);
        }
        drawTank(th, l + TANK_X, t + TANK_Y);
        drawAreaButton(th, l + AREA_X, t + AREA_Y, isOverAreaButton(mx - l, my - t));
        drawMoveButtons(th, l, t, moveButtonAt(mx - l, my - t));
        // Pfeil vom Eingang zum Ausgang
        int x = l + ContainerFarmersBox.IN_X + 23, y = t + ContainerFarmersBox.CAPTURE_Y + 8;
        drawRect(x, y - 1, x + 15, y + 1, th.arrow);
        for (int k = 0; k < 5; k++) drawRect(x + 15 + k, y - 4 + k, x + 16 + k, y + 4 - k, th.arrow);
    }

    /** Schalter fuer die Geisterbloecke; gruen, solange sie zu sehen sind. */
    private void drawAreaButton(GuiTheme th, int x, int y, boolean hover) {
        drawButton(th, x, y, AREA_W, hover, c.box.isAreaShown());
        String text = I18n.format(KEY + "area");
        fontRendererObj.drawString(text, x + (AREA_W - fontRendererObj.getStringWidth(text)) / 2, y + 3, th.text);
    }

    private static void drawButton(GuiTheme th, int x, int y, int w, boolean hover, boolean on) {
        drawRect(x, y, x + w, y + AREA_H, th.border);
        drawRect(x + 1, y + 1, x + w - 1, y + AREA_H - 1, on ? th.rowSelected : th.listFill);
        if (hover) drawRect(x + 1, y + 1, x + w - 1, y + AREA_H - 1, th.rowHover);
    }

    /** Pfeile zum Verschieben des Felds; grau, wenn es sich in diese Richtung nicht schieben laesst. */
    private void drawMoveButtons(GuiTheme th, int l, int t, int hovered) {
        for (int i = 0; i < 4; i++) {
            boolean enabled = c.box.canMoveField(direction(i));
            int x = l + MOVE_X + i * MOVE_STEP, y = t + AREA_Y;
            drawButton(th, x, y, MOVE_SIZE, enabled && hovered == i, false);
            int color = enabled ? 0xFF000000 | th.text : th.scrollTrack;
            for (int k = 0; k < 4; k++) {
                int tip = i == LEFT || i == UP ? 4 + k : 8 - k;
                if (i == UP || i == DOWN) drawRect(x + 6 - k, y + tip, x + 7 + k, y + tip + 1, color);
                else drawRect(x + tip, y + 6 - k, x + tip + 1, y + 7 + k, color);
            }
        }
    }

    /** Pfeil unter der Maus oder -1. */
    private static int moveButtonAt(int rx, int ry) {
        int x = rx - MOVE_X;
        if (x < 0 || x >= 4 * MOVE_STEP || x % MOVE_STEP >= MOVE_SIZE || ry < AREA_Y || ry >= AREA_Y + AREA_H)
            return -1;
        return x / MOVE_STEP;
    }

    /** Himmelsrichtung eines Pfeils aus Sicht des Spielers: Der Pfeil nach oben schiebt das Feld von ihm weg. */
    private int direction(int button) {
        int look = MathHelper.floor_double(mc.thePlayer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        switch (button) {
            case LEFT:
                return Direction.rotateLeft[look];
            case RIGHT:
                return Direction.rotateRight[look];
            case DOWN:
                return Direction.rotateOpposite[look];
            default:
                return look;
        }
    }

    private static boolean isOverAreaButton(int rx, int ry) {
        return rx >= AREA_X && rx < AREA_X + AREA_W && ry >= AREA_Y && ry < AREA_Y + AREA_H;
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        int rx = mx - guiLeft, ry = my - guiTop, move = moveButtonAt(rx, ry);
        if (button != 0 || move < 0 && !isOverAreaButton(rx, ry)) {
            super.mouseClicked(mx, my, button);
            return;
        }
        if (move >= 0 && !c.box.canMoveField(direction(move))) return;
        mc.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
        mc.playerController.sendEnchantPacket(
            c.windowId,
            move < 0 ? ContainerFarmersBox.BUTTON_AREA : ContainerFarmersBox.BUTTON_MOVE + direction(move));
    }

    /** Essenstank: Balken mit Hungerkeule davor. */
    private void drawTank(GuiTheme th, int x, int y) {
        drawRect(x - 1, y - 1, x + TANK_W + 1, y + TANK_H + 1, th.listDark);
        drawRect(x, y, x + TANK_W, y + TANK_H, th.listFill);
        int filled = TANK_W * c.food / c.box.maxFood();
        drawRect(x, y, x + filled, y + TANK_H, TANK_FILL);
        drawRect(x, y, x + filled, y + 3, TANK_SHINE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(icons);
        drawTexturedModalRect(x + 4, y + 4, 16, 27, 9, 9);
        drawTexturedModalRect(x + 4, y + 4, 52, 27, 9, 9);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        GuiTheme th = GuiTheme.get(Config.darkMode);
        String title = I18n.format(c.box.getInventoryName());
        fontRendererObj.drawString(title, (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, th.title);
        String status = I18n.format(
            KEY + "status."
                + c.status.name()
                    .toLowerCase(Locale.ROOT));
        fontRendererObj.drawSplitString(status, STATUS_X, 18, xSize - STATUS_X - 6, th.text);
        String workers = c.workers + "/"
            + c.box.getTier()
                .maxWorkers();
        fontRendererObj.drawString(
            workers,
            WORKERS_X + (WORKERS_W - fontRendererObj.getStringWidth(workers)) / 2,
            WORKERS_Y,
            th.text);
        String food = new DecimalFormat("0.##").format(c.food / (double) TileFarmersBox.FOOD_PER_SHANK) + " / "
            + c.box.maxFood() / TileFarmersBox.FOOD_PER_SHANK;
        fontRendererObj.drawStringWithShadow(
            food,
            TANK_X + (TANK_W - fontRendererObj.getStringWidth(food)) / 2,
            TANK_Y + 4,
            0xFFFFFF);
        fontRendererObj.drawString(I18n.format(KEY + "harvest"), 8, ContainerFarmersBox.STORAGE_Y - 11, th.title);
        fontRendererObj.drawString(I18n.format("container.inventory"), 8, ContainerFarmersBox.INV_Y - 11, th.title);
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        super.drawScreen(mx, my, partialTicks);
        int rx = mx - guiLeft, ry = my - guiTop;
        if (isOverEmptySlot(TileFarmersBox.IN, rx, ry)) tooltip(mx, my, "input_filled", "input_empty");
        else if (isOverEmptySlot(TileFarmersBox.FOOD, rx, ry)) tooltip(mx, my, "food");
        else if (isOverEmptySlot(TileFarmersBox.UPGRADE, rx, ry))
            drawHoveringText(upgradeHint(), mx, my, fontRendererObj);
        else if (rx >= TANK_X && rx < TANK_X + TANK_W && ry >= TANK_Y && ry < TANK_Y + TANK_H)
            tooltip(mx, my, "tank", "tank_cost");
        else if (rx >= WORKERS_X && rx < WORKERS_X + WORKERS_W && ry >= WORKERS_Y && ry < WORKERS_Y + WORKERS_H)
            tooltip(mx, my, "workers", "workers_hint");
        else if (isOverAreaButton(rx, ry)) tooltip(mx, my, "area_hint");
        else if (moveButtonAt(rx, ry) >= 0) tooltip(mx, my, MOVE_KEYS[moveButtonAt(rx, ry)], "move_hint");
    }

    private List<String> upgradeHint() {
        FieldTier tier = c.box.getTier(), next = tier.next();
        List<String> lines = new ArrayList<>();
        lines.add(I18n.format(KEY + "upgrade", tier.fieldSize, tier.fieldSize));
        if (next == null) lines.add(I18n.format(KEY + "upgrade_done"));
        else lines.add(
            I18n.format(
                KEY + "upgrade_next",
                ModBlocks.fieldUpgrade.stack(next)
                    .getDisplayName(),
                next.fieldSize,
                next.fieldSize));
        if (next != null && next.addsWorker()) lines.add(I18n.format(KEY + "upgrade_worker"));
        return lines;
    }

    private boolean isOverEmptySlot(int index, int rx, int ry) {
        Slot s = (Slot) inventorySlots.inventorySlots.get(index);
        int x = rx - s.xDisplayPosition, y = ry - s.yDisplayPosition;
        return !s.getHasStack() && x >= 0 && x < 16 && y >= 0 && y < 16;
    }

    private void tooltip(int mx, int my, String... keys) {
        List<String> lines = new ArrayList<>();
        for (String key : keys) lines.add(I18n.format(KEY + key));
        drawHoveringText(lines, mx, my, fontRendererObj);
    }
}
