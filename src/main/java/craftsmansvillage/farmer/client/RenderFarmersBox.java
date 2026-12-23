package craftsmansvillage.farmer.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.tile.PicnicSpot;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/**
 * Zeigt den Tisch fuer die Pause und den Erntebereich: Geisterbloecke auf den aeussersten Feldern, die noch geerntet
 * werden.
 */
@SideOnly(Side.CLIENT)
public class RenderFarmersBox extends TileEntitySpecialRenderer {

    /** Abstand zum Blockrand, damit die Bloecke einzeln erkennbar sind und nichts flackert. */
    private static final double INSET = 0.06D;
    private static final int COLOR = 0x5CE05C, FACE_ALPHA = 70, EDGE_ALPHA = 200;
    /** So weit darf der Boden ueber oder unter der Box liegen. */
    private static final int MAX_STEP = 4;

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        TileFarmersBox box = (TileFarmersBox) te;
        if (MinecraftForgeClient.getRenderPass() == 1) drawArea(box, x, y, z);
        else {
            PicnicSpot spot = box.getPicnic();
            if (spot == null) return;
            bindTexture(PicnicTable.TEXTURE);
            PicnicTable.draw(
                box.getWorldObj(),
                spot,
                x + spot.tableX() - box.xCoord + 0.5D,
                y + spot.floorY() - box.yCoord,
                z + spot.tableZ() - box.zCoord + 0.5D);
        }
    }

    private static void drawArea(TileFarmersBox box, double x, double y, double z) {
        if (!box.isAreaShown()) return;

        float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        GL11.glPushMatrix();
        GL11.glTranslated(x - box.xCoord, y - box.yCoord, z - box.zCoord);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glDepthMask(false);
        GL11.glLineWidth(2.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);

        int size = box.fieldSize(), minX = box.minX(), minZ = box.minZ();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (i > 0 && j > 0 && i < size - 1 && j < size - 1) continue;
                int bx = minX + i, bz = minZ + j;
                drawGhost(bx, groundY(box.getWorldObj(), bx, box.yCoord, bz), bz);
            }
        }

        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
    }

    /** Der freie Platz auf dem Boden, der der Box in der Hoehe am naechsten ist. */
    private static int groundY(World world, int x, int y, int z) {
        for (int step = 0; step <= MAX_STEP; step++) {
            if (isGround(world, x, y + step, z)) return y + step;
            if (isGround(world, x, y - step, z)) return y - step;
        }
        return y;
    }

    private static boolean isGround(World world, int x, int y, int z) {
        return !world.getBlock(x, y, z)
            .getMaterial()
            .blocksMovement() && world.getBlock(x, y - 1, z)
                .getMaterial()
                .blocksMovement();
    }

    private static void drawGhost(int x, int y, int z) {
        double x0 = x + INSET, y0 = y + INSET, z0 = z + INSET;
        double x1 = x + 1 - INSET, y1 = y + 1 - INSET, z1 = z + 1 - INSET;
        Tessellator t = Tessellator.instance;

        t.startDrawingQuads();
        t.setColorRGBA_I(COLOR, FACE_ALPHA);
        for (double fy : new double[] { y0, y1 }) quad(t, x0, fy, z0, x1, fy, z0, x1, fy, z1, x0, fy, z1);
        for (double fz : new double[] { z0, z1 }) quad(t, x0, y0, fz, x1, y0, fz, x1, y1, fz, x0, y1, fz);
        for (double fx : new double[] { x0, x1 }) quad(t, fx, y0, z0, fx, y0, z1, fx, y1, z1, fx, y1, z0);
        t.draw();

        t.startDrawing(GL11.GL_LINES);
        t.setColorRGBA_I(COLOR, EDGE_ALPHA);
        for (double a : new double[] { y0, y1 }) for (double b : new double[] { z0, z1 }) line(t, x0, a, b, x1, a, b);
        for (double a : new double[] { x0, x1 }) for (double b : new double[] { z0, z1 }) line(t, a, y0, b, a, y1, b);
        for (double a : new double[] { x0, x1 }) for (double b : new double[] { y0, y1 }) line(t, a, b, z0, a, b, z1);
        t.draw();
    }

    private static void quad(Tessellator t, double... c) {
        for (int i = 0; i < c.length; i += 3) t.addVertex(c[i], c[i + 1], c[i + 2]);
    }

    private static void line(Tessellator t, double... c) {
        quad(t, c);
    }
}
