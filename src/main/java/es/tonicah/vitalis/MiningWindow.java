package es.tonicah.vitalis;

import net.minecraft.nbt.CompoundTag;

final class MiningWindow {
    static final int INTENSE = 61;
    private static final String TIMES = "miningTimes";
    private static final String CURSOR = "miningCursor";

    static void record(CompoundTag data) {
        long[] times = data.getLongArray(TIMES);
        if (times.length != INTENSE) {
            times = new long[INTENSE];
            data.putLongArray(TIMES, times);
        }
        int cursor = Math.floorMod(data.getInt(CURSOR), INTENSE);
        times[cursor] = data.getLong("age") + 1;
        data.putInt(CURSOR, (cursor + 1) % INTENSE);
    }

    static long nextExpiry(CompoundTag data) {
        long cutoff = data.getLong("age") - AcquisitionConfig.MINING_WINDOW.get() + 1;
        long first = Long.MAX_VALUE;
        for (long time : data.getLongArray(TIMES)) {
            if (time > 0 && time >= cutoff) first = Math.min(first, time);
        }
        return first == Long.MAX_VALUE ? 0 : first - cutoff + 1;
    }

    static int count(CompoundTag data) {
        data.remove("minedBlocks");
        if (!data.contains(TIMES)) return 0;
        long cutoff = data.getLong("age") - AcquisitionConfig.MINING_WINDOW.get() + 1;
        int count = 0;
        for (long time : data.getLongArray(TIMES)) {
            if (time > 0 && time >= cutoff) count++;
        }
        if (count == 0) {
            data.remove(TIMES);
            data.remove(CURSOR);
        }
        return count;
    }
}
