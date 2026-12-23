package craftsmansvillage.farmer;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import craftsmansvillage.farmer.client.RenderFarmer;
import craftsmansvillage.farmer.client.RenderFarmersBox;
import craftsmansvillage.farmer.tile.TileFarmersBox;

/** Nur Client: Renderer usw. */
public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileFarmersBox.class, new RenderFarmersBox());
        RenderFarmer farmer = new RenderFarmer();
        MinecraftForge.EVENT_BUS.register(farmer);
        FMLCommonHandler.instance()
            .bus()
            .register(farmer);
    }
}
