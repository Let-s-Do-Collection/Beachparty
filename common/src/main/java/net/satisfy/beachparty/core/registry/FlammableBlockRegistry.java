package net.satisfy.beachparty.core.registry;

import net.satisfy.foundation.flammable.FoundationFlammables;

import static net.satisfy.beachparty.core.registry.ObjectRegistry.*;

public class FlammableBlockRegistry {
    public static void init() {
        FoundationFlammables.wood(PALM_LOG, PALM_WOOD, STRIPPED_PALM_LOG, STRIPPED_PALM_WOOD, PALM_PLANKS, PALM_FLOORBOARD, PALM_STAIRS, PALM_SLAB, PALM_FENCE, PALM_FENCE_GATE, PALM_TABLE, PALM_BAR, PALM_CABINET, PALM_CHAIR, PALM_BAR_STOOL, BEACH_CHAIR, HOODED_BEACH_CHAIR, BEACH_SUN_LOUNGER);
        FoundationFlammables.plant(PALM_LEAVES);
        FoundationFlammables.hay(THATCH, THATCH_STAIRS, THATCH_SLAB);
        FoundationFlammables.wool(BEACH_TOWEL, BEACH_PARASOL);
    }
}
