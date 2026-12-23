package craftsmansvillage.farmer.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.tile.PicnicSpot;

/** Tisch mit Picknick und vier Hockern, aus Quadern in 1/16 Bloecken; der Ursprung ist die Tischmitte am Boden. */
@SideOnly(Side.CLIENT)
final class PicnicTable {

    static final ResourceLocation TEXTURE = new ResourceLocation(
        CraftsmansVillageFarmer.MODID,
        "textures/entity/picnic.png");

    /** Felder der Textur, 4x4 Stueck zu je 16x16 Pixeln. */
    private static final int CLOTH = 0, WOOD = 1, DARK_WOOD = 2, SEAT = 3, PIE = 4, CRUST = 5, BREAD = 6, MELON = 7,
        RIND = 8, BASKET = 9, NAPKIN = 10, JUG = 11, LEMONADE = 12, CHEESE = 13, PLATE = 14, APPLE = 15;
    private static final double PIXEL = 1.0D / 16.0D, TILE = 0.25D, TABLE = 11.5D, STOOL = 5.6D;

    private PicnicTable() {}

    /** x, y, z: Mitte des Tischs am Boden, relativ zur Kamera. Die Textur ist schon gebunden. */
    static void draw(World world, PicnicSpot spot, double x, double y, double z) {
        float lightX = OpenGlHelper.lastBrightnessX, lightY = OpenGlHelper.lastBrightnessY;
        int light = world.getLightBrightnessForSkyBlocks(spot.tableX(), spot.floorY(), spot.tableZ(), 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 0xFFFF, light >> 16);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glScaled(PIXEL, PIXEL, PIXEL);
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        table(t);
        picnic(t);
        for (int i = 0; i < 4; i++) stool(t, i == 0 ? 16 : i == 1 ? -16 : 0, i == 2 ? 16 : i == 3 ? -16 : 0);
        t.draw();
        GL11.glDisable(GL11.GL_NORMALIZE);
        GL11.glPopMatrix();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
    }

    private static void table(Tessellator t) {
        for (int i = -1; i <= 1; i += 2) {
            for (int k = -1; k <= 1; k += 2) box(t, i * 5.5D, 0, k * 5.5D, 2, TABLE - 1, 2, DARK_WOOD, DARK_WOOD);
        }
        box(t, 0, TABLE - 1, 0, 16, 1, 16, WOOD, WOOD);
        // Tischdecke, haengt an den Raendern etwas ueber
        box(t, 0, TABLE - 1.8D, 0, 16.4D, 1.9D, 16.4D, CLOTH, CLOTH);
    }

    private static void picnic(Tessellator t) {
        double y = TABLE + 0.1D;
        box(t, -3.6D, y, -3.4D, 5.5D, 3.2D, 4, NAPKIN, BASKET);
        box(t, -6.1D, y + 3.2D, -3.4D, 0.5D, 2, 0.6D, BASKET, BASKET);
        box(t, -1.1D, y + 3.2D, -3.4D, 0.5D, 2, 0.6D, BASKET, BASKET);
        box(t, -3.6D, y + 5.2D, -3.4D, 5.5D, 0.5D, 0.6D, BASKET, BASKET);
        box(t, 3.4D, y, 3.2D, 5.6D, 0.3D, 5.6D, PLATE, PLATE);
        box(t, 3.4D, y + 0.3D, 3.2D, 4.6D, 1.4D, 4.6D, PIE, CRUST);
        box(t, 4, y, -4, 2.6D, 4, 2.6D, LEMONADE, JUG);
        box(t, 5.6D, y + 1, -4, 0.7D, 2.2D, 0.7D, JUG, JUG);
        box(t, 1, y, -5.6D, 1.3D, 1.8D, 1.3D, LEMONADE, JUG);
        box(t, -3.8D, y, 2, 5, 0.3D, 3, WOOD, WOOD);
        box(t, -4.4D, y + 0.3D, 2, 3, 1.7D, 1.9D, BREAD, BREAD);
        box(t, -1.9D, y + 0.3D, 2, 0.9D, 1.1D, 1.6D, CHEESE, CHEESE);
        box(t, -4.6D, y, 5.6D, 3.4D, 0.5D, 1.4D, RIND, RIND);
        box(t, -4.6D, y + 0.5D, 5.6D, 2.8D, 1.3D, 1.1D, MELON, MELON);
        box(t, -0.6D, y, 5.8D, 1.4D, 1.4D, 1.4D, APPLE, APPLE);
        box(t, 6.6D, y, -0.4D, 1.4D, 1.4D, 1.4D, APPLE, APPLE);
    }

    private static void stool(Tessellator t, double x, double z) {
        for (int i = -1; i <= 1; i += 2) {
            for (int k = -1; k <= 1; k += 2) {
                box(t, x + i * 2.2D, 0, z + k * 2.2D, 1.2D, STOOL - 1, 1.2D, DARK_WOOD, DARK_WOOD);
            }
        }
        box(t, x, STOOL - 1, z, 7, 1, 7, SEAT, WOOD);
    }

    /** Quader mit der Mitte (cx, cz) und der Unterkante y; ein Pixel der Textur ist 1/16 Block gross. */
    private static void box(Tessellator t, double cx, double y, double cz, double w, double h, double d, int top,
        int side) {
        double x0 = cx - w / 2, x1 = cx + w / 2, z0 = cz - d / 2, z1 = cz + d / 2, y1 = y + h;
        t.setNormal(0, 1, 0);
        face(t, top, w, d, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        t.setNormal(0, -1, 0);
        face(t, side, w, d, x0, y, z1, x0, y, z0, x1, y, z0, x1, y, z1);
        t.setNormal(0, 0, 1);
        face(t, side, w, h, x0, y1, z1, x0, y, z1, x1, y, z1, x1, y1, z1);
        t.setNormal(0, 0, -1);
        face(t, side, w, h, x1, y1, z0, x1, y, z0, x0, y, z0, x0, y1, z0);
        t.setNormal(1, 0, 0);
        face(t, side, d, h, x1, y1, z1, x1, y, z1, x1, y, z0, x1, y1, z0);
        t.setNormal(-1, 0, 0);
        face(t, side, d, h, x0, y1, z0, x0, y, z0, x0, y, z1, x0, y1, z1);
    }

    /** Ecken: oben links, unten links, unten rechts, oben rechts. */
    private static void face(Tessellator t, int tile, double width, double height, double... c) {
        double u0 = tile % 4 * TILE, v0 = tile / 4 * TILE;
        double u1 = u0 + TILE * Math.min(1, width / 16), v1 = v0 + TILE * Math.min(1, height / 16);
        t.addVertexWithUV(c[0], c[1], c[2], u0, v0);
        t.addVertexWithUV(c[3], c[4], c[5], u0, v1);
        t.addVertexWithUV(c[6], c[7], c[8], u1, v1);
        t.addVertexWithUV(c[9], c[10], c[11], u1, v0);
    }
}
