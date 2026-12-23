package craftsmansvillage.farmer.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Dorfbewohner als Bauer: Strohhut, Latzhose, freie Arme und Knie, damit er am Tisch sitzen kann. */
@SideOnly(Side.CLIENT)
public class ModelFarmer extends ModelBase {

    private static final float DEGREES = (float) Math.PI / 180.0F;
    /** So weit sinkt er beim Sitzen, in 1/16 Bloecken: Die Oberschenkel liegen dann auf dem Hocker. */
    private static final float SIT_DEPTH = 4.0F;
    /** Alle paar Sekunden ein Bissen: Dauer einer Runde und davon der Anteil mit der Hand am Mund, in Ticks. */
    private static final float MEAL_TICKS = 110.0F, BITE_TICKS = 40.0F;

    boolean sitting;

    private final ModelRenderer head, body, rightArm, leftArm;
    private final ModelRenderer[] thighs = new ModelRenderer[2], shins = new ModelRenderer[2];

    public ModelFarmer() {
        textureWidth = 64;
        textureHeight = 64;
        head = part(0, 31, 0, 0, 0);
        head.addBox(-4, -10, -4, 8, 10, 8);
        head.addChild(box(32, 31, 0, -2, 0, -1, -1, -6, 2, 4, 2));
        head.addChild(box(0, 0, 0, -8, 0, -7, 0, -7, 14, 1, 14));
        ModelRenderer crown = part(0, 17, 0, -8, 0);
        crown.addBox(-4, -4, -4, 8, 4, 8, 0.5F);
        head.addChild(crown);
        body = box(32, 37, 0, 0, 0, -4, 0, -3, 8, 12, 6);
        rightArm = box(40, 17, -5, 2, 0, -3, -2, -2, 4, 12, 4);
        leftArm = part(40, 17, 5, 2, 0);
        leftArm.mirror = true;
        leftArm.addBox(-1, -2, -2, 4, 12, 4);
        for (int i = 0; i < 2; i++) {
            thighs[i] = box(0, 49, i == 0 ? -2 : 2, 12, 0, -2, 0, -2, 4, 6, 4);
            shins[i] = box(16, 50, 0, 6, 0, -2, 0, -2, 4, 6, 4);
            thighs[i].addChild(shins[i]);
        }
    }

    private ModelRenderer part(int u, int v, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.setRotationPoint(x, y, z);
        return part;
    }

    private ModelRenderer box(int u, int v, float x, float y, float z, float bx, float by, float bz, int w, int h,
        int d) {
        ModelRenderer part = part(u, v, x, y, z);
        part.addBox(bx, by, bz, w, h, d);
        return part;
    }

    @Override
    public void render(Entity entity, float swing, float swingAmount, float age, float yaw, float pitch, float scale) {
        setRotationAngles(swing, swingAmount, age, yaw, pitch, scale, entity);
        GL11.glPushMatrix();
        if (sitting) GL11.glTranslatef(0.0F, SIT_DEPTH * scale, 0.0F);
        head.render(scale);
        body.render(scale);
        rightArm.render(scale);
        leftArm.render(scale);
        for (ModelRenderer thigh : thighs) thigh.render(scale);
        GL11.glPopMatrix();
    }

    @Override
    public void setRotationAngles(float swing, float swingAmount, float age, float yaw, float pitch, float scale,
        Entity entity) {
        head.rotateAngleY = yaw * DEGREES;
        head.rotateAngleX = pitch * DEGREES;
        float breath = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
        rightArm.rotateAngleZ = breath;
        leftArm.rotateAngleZ = -breath;
        rightArm.rotateAngleY = leftArm.rotateAngleY = 0.0F;
        if (sitting) {
            // Haende auf dem Tisch, ab und zu fuehrt er die rechte zum Mund
            float time = (age + entity.getEntityId() * 37) % MEAL_TICKS;
            float bite = time < BITE_TICKS ? MathHelper.sin(time / BITE_TICKS * (float) Math.PI) : 0.0F;
            rightArm.rotateAngleX = -1.15F - 0.75F * bite;
            rightArm.rotateAngleY = -0.2F - 0.35F * bite;
            leftArm.rotateAngleX = -1.15F;
            leftArm.rotateAngleY = 0.25F;
            for (int i = 0; i < 2; i++) {
                thighs[i].rotateAngleX = -90.0F * DEGREES;
                thighs[i].rotateAngleY = (i == 0 ? 6.0F : -6.0F) * DEGREES;
                shins[i].rotateAngleX = 85.0F * DEGREES;
            }
            return;
        }
        float stride = MathHelper.cos(swing * 0.6662F) * swingAmount;
        rightArm.rotateAngleX = -stride;
        leftArm.rotateAngleX = stride;
        for (int i = 0; i < 2; i++) {
            float leg = (i == 0 ? stride : -stride) * 1.2F;
            thighs[i].rotateAngleX = leg;
            thighs[i].rotateAngleY = 0.0F;
            shins[i].rotateAngleX = Math.max(0.0F, leg) * 0.6F;
        }
    }
}
