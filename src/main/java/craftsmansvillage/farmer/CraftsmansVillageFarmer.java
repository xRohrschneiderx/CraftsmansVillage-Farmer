package craftsmansvillage.farmer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.bettertrading.BetterTrading;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Addon zu Craftsman's Village; laedt nur zusammen mit der Haupt-Mod und immer nach ihr. */
@Mod(
    modid = CraftsmansVillageFarmer.MODID,
    name = CraftsmansVillageFarmer.NAME,
    version = Tags.VERSION,
    dependencies = "required-after:" + BetterTrading.MODID
        + "@[1.3.2,);after:harvestcraft;after:cropsnh;after:EnderIO;after:gregtech;after:dreamcraft",
    acceptedMinecraftVersions = "[1.7.10]")
public class CraftsmansVillageFarmer {

    public static final String MODID = "craftsmansvillagefarmer";
    public static final String NAME = "Craftsman's Village - Farmer";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @Mod.Instance(MODID)
    public static CraftsmansVillageFarmer instance;

    @SidedProxy(
        clientSide = "craftsmansvillage.farmer.ClientProxy",
        serverSide = "craftsmansvillage.farmer.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
