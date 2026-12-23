package craftsmansvillage.farmer.compat.nei;

import java.util.regex.Pattern;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import codechicken.nei.SearchField.SearchParserProvider;
import codechicken.nei.SearchTokenParser.SearchMode;
import codechicken.nei.api.API;
import codechicken.nei.api.ItemFilter;
import craftsmansvillage.farmer.CraftsmansVillageFarmer;

/** Findet die Gegenstaende dieser Mod in NEI auch dann ueber den Modnamen, wenn kein @ davor steht. */
final class ModNameSearch extends SearchParserProvider {

    /** NEI verlangt fuer jede Suche ein eigenes Zeichen; dieses kann niemand versehentlich eintippen. */
    private static final char PREFIX = '\uE0CF';
    private static final String REGISTRY_PREFIX = CraftsmansVillageFarmer.MODID + ":";

    private ModNameSearch() {
        super(PREFIX, "craftsmansvillagefarmer", EnumChatFormatting.LIGHT_PURPLE, ModNameSearch::filter);
    }

    static void register() {
        API.addSearchProvider(new ModNameSearch());
    }

    @Override
    public SearchMode getSearchMode() {
        return SearchMode.ALWAYS;
    }

    private static ItemFilter filter(Pattern pattern) {
        boolean matches = pattern.matcher(CraftsmansVillageFarmer.NAME)
            .find();
        return stack -> matches && isOurs(stack);
    }

    private static boolean isOurs(ItemStack stack) {
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        return name != null && name.startsWith(REGISTRY_PREFIX);
    }
}
