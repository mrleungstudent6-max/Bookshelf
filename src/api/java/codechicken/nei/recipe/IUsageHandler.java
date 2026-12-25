package codechicken.nei.recipe;

/** Signatures of the NotEnoughItems API. Only used to compile, this is not included in the mod. */
public interface IUsageHandler extends IRecipeHandler {

    IUsageHandler getUsageHandler (String inputId, Object... ingredients);

}
