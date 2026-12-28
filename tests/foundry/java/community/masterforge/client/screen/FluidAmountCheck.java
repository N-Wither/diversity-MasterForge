package community.masterforge.client.screen;

import community.masterforge.registry.ModFluids.Metal;

public final class FluidAmountCheck {
    public static void verify() {
        check(Metal.ROSE_GOLD, 180, false, "2 ingots");
        check(Metal.ROSE_GOLD, 180, true, "180 mB");
        check(Metal.IRON, 915, false, "1 block 1 ingot 1 nugget 5 mB");
        check(Metal.EMERALD, 1120, false, "1 block 2 gems 20 mB");
        check(Metal.LAVA, 800, false, "800 mB");
    }

    private static void check(Metal metal, int amount, boolean shift, String expected) {
        String actual = SmelteryScreen.storedAmount(metal, amount, shift).getString();
        if(!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
    }
}
