package baubles.api;

/** Signatures of the Baubles API. Only used to compile, this is not included in the mod. */
public enum BaubleType {

    AMULET, RING, BELT, TRINKET, HEAD, BODY, CHARM;

    public boolean hasSlot (int slot) {

        throw new UnsupportedOperationException();
    }

    public int[] getValidSlots () {

        throw new UnsupportedOperationException();
    }
}
