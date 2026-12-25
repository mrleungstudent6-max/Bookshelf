package codechicken.nei.recipe;

/** Signatures of the NotEnoughItems API. Only used to compile, this is not included in the mod. */
public interface ICraftingHandler extends IRecipeHandler {

    ICraftingHandler getRecipeHandler (String outputId, Object... results);

}
