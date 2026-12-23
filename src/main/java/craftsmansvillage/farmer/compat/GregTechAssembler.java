package craftsmansvillage.farmer.compat;

import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipeBuilder;

/** Einzige Klasse, die GregTech direkt benutzt; sie darf nur geladen werden, wenn es installiert ist. */
final class GregTechAssembler {

    private static final int TICKS_PER_SECOND = 20;
    private static final ItemList[] ARMS = { ItemList.Robot_Arm_LV, ItemList.Robot_Arm_MV, ItemList.Robot_Arm_HV,
        ItemList.Robot_Arm_EV, ItemList.Robot_Arm_IV };
    private static final ItemList[] CONVEYORS = { ItemList.Conveyor_Module_LV, ItemList.Conveyor_Module_MV,
        ItemList.Conveyor_Module_HV, ItemList.Conveyor_Module_EV, ItemList.Conveyor_Module_IV };

    private GregTechAssembler() {}

    /** Roboterarm oder Foerderband, voltage 1 = LV. */
    static ItemStack part(int voltage, boolean arm) {
        return (arm ? ARMS : CONVEYORS)[voltage - 1].get(1);
    }

    /** inputs: Gegenstaende oder {Name im Erzlexikon, Anzahl}; false, wenn GregTech das Rezept nicht annimmt. */
    static boolean add(ItemStack result, int voltage, int seconds, int solder, Object... inputs) {
        for (Object input : inputs) if (input == null) return false;
        GTRecipeBuilder recipe = GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .itemOutputs(result);
        if (solder > 0) recipe.fluidInputs(Materials.SolderingAlloy.getMolten(solder));
        return !recipe.duration(seconds * TICKS_PER_SECOND)
            .eut(GTValues.VP[voltage])
            .addTo(RecipeMaps.assemblerRecipes)
            .isEmpty();
    }
}
