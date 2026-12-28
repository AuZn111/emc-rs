package com.wintercogs.emcrs.logic;

/**
 * Client-side state of the transmutation-table gate, synced from the server.
 */
public final class GateClientState {
    private static volatile boolean unlocked;

    private GateClientState() {
    }

    public static void setUnlocked(boolean value) {
        unlocked = value;
    }

    public static boolean isUnlocked() {
        return unlocked;
    }
}
