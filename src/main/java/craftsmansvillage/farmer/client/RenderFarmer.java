package craftsmansvillage.farmer.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderLivingEvent;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.tile.PicnicSpot;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Zeichnet angestellte Dorfbewohner als Bauern; alle anderen und die Wesen selbst bleiben unveraendert. */
@SideOnly(Side.CLIENT)
public class RenderFarmer extends RenderLiving {

    /** Vanilla zeichnet Dorfbewohner etwas kleiner als ihr Modell. */
    private static final float SCALE = 0.9375F;
    /** Jeder Platz in der Mannschaft hat seine Hemdfarbe. */
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[4];
    static {
        for (int i = 0; i < TEXTURES.length; i++) {
            TEXTURES[i] = new ResourceLocation(CraftsmansVillageFarmer.MODID, "textures/entity/farmer_" + i + ".png");
        }
    }

    private final ModelFarmer model;
    private int shirt;
    private float partialTicks;

    public RenderFarmer() {
        super(new ModelFarmer(), 0.5F);
        model = (ModelFarmer) mainModel;
    }

    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent event) {
        partialTicks = event.renderTickTime;
    }

    @SubscribeEvent
    public void onRender(RenderLivingEvent.Pre event) {
        if (event.renderer == this || !(event.entity instanceof EntityVillager)) return;
        EntityVillager villager = (EntityVillager) event.entity;
        TileFarmersBox box = TileFarmersBox.crewBoxOf(villager);
        if (box == null) return;
        event.setCanceled(true);
        int index = box.crewIndex(villager);
        shirt = index % TEXTURES.length;
        model.sitting = box.isSeated(index);
        if (model.sitting) {
            PicnicSpot picnic = box.getPicnic();
            villager.renderYawOffset = villager.prevRenderYawOffset = picnic.seatYaw(index);
        }
        setRenderManager(RenderManager.instance);
        doRender(villager, event.x, event.y, event.z, villager.rotationYaw, partialTicks);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        GL11.glScalef(SCALE, SCALE, SCALE);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[shirt];
    }
}
