package com.buzzin.util;

public class AxePlacementContext {
    private static final ThreadLocal<Boolean> SUPPRESS_FALLING_ON_PLACE =
            ThreadLocal.withInitial(() -> false);

    public static boolean shouldSuppressFallingOnPlace() {
        return SUPPRESS_FALLING_ON_PLACE.get();
    }

    public static void runSuppressingFallingOnPlace(Runnable action) {
        boolean previous = SUPPRESS_FALLING_ON_PLACE.get();

        SUPPRESS_FALLING_ON_PLACE.set(true);

        try {
            action.run();
        } finally {
            SUPPRESS_FALLING_ON_PLACE.set(previous);
        }
    }
}