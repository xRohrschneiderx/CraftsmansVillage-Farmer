package craftsmansvillage.farmer;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import craftsmansvillage.farmer.block.ModBlocks;
import craftsmansvillage.farmer.compat.CropHandlers;

public class CommonProxy {

    // Blocks/Items registrieren
    public void preInit(FMLPreInitializationEvent event) {
        CraftsmansVillageFarmer.LOG.info(CraftsmansVillageFarmer.NAME + " " + Tags.VERSION + " wird geladen");
        ModBlocks.register();
    }

    // GUI-Handler, Netzwerk registrieren
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(CraftsmansVillageFarmer.instance, new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new WorkerProtection());
    }

    // Rezepte und Integration mit anderen Mods
    public void postInit(FMLPostInitializationEvent event) {
        ModBlocks.registerRecipes();
        CropHandlers.init();
    }
}
