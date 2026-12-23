package craftsmansvillage.farmer;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import craftsmansvillage.farmer.client.RenderFarmersBox;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Nur Client: Renderer usw. */
public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileFarmersBox.class, new RenderFarmersBox());
    }
}
