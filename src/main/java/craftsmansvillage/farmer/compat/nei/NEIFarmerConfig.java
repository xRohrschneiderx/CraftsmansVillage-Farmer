package craftsmansvillage.farmer.compat.nei;

import codechicken.nei.api.IConfigureNEI;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;
import craftsmansvillage.farmer.Tags;

/** NEI findet diese Klasse ueber ihren Namen (NEI...Config) und laedt sie nur auf dem Client. */
public class NEIFarmerConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        try {
            ModNameSearch.register();
        } catch (LinkageError e) {
            // Aeltere NEI-Versionen kennen diese Schnittstelle nicht, dort hilft nur die Suche mit @
            CraftsmansVillageFarmer.LOG.info("This version of NEI cannot search for the mod name without @");
        }
    }

    @Override
    public String getName() {
        return CraftsmansVillageFarmer.NAME;
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
