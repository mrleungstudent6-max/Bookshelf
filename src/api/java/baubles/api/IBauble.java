package baubles.api;

import net.minecraft.item.ItemStack;

/** Signatures of the Baubles API. Only used to compile, this is not included in the mod. */
public interface IBauble {

    BaubleType getBaubleType (ItemStack stack);
}
