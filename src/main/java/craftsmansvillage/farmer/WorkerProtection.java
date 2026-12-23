package craftsmansvillage.farmer;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Angestellte Dorfbewohner nehmen im Feld keinen Schaden durch Beerenstraeucher und stachelige Pflanzen. */
public class WorkerProtection {

    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        String source = event.source.damageType;
        if (!"cactus".equals(source) && !"sweetBerryBush".equals(source)) return;
        if (event.entity instanceof EntityVillager && TileFarmersBox.isEmployed((EntityVillager) event.entity)) {
            event.setCanceled(true);
        }
    }
}
