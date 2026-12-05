package net.klingt.akai.midimix;

import java.util.BitSet;

/**
 * Recognizes the MIDImix Send All snapshot without confusing ordinary
 * individual knob/fader movements with a button press.
 */
final class SendAllDetector {
    private static final int CONTROL_CHANGE_STATUS = 0xB0;
    private static final int MIDI_CHANNEL_MASK = 0x0F;
    private final BitSet expected = new BitSet(128);
    private final BitSet received = new BitSet(128);
    private final int expectedCount;
    private final long windowNanos;
    private long burstStartedAt = Long.MIN_VALUE;

    SendAllDetector(final int[] controlChanges, final long windowNanos) {
        if (controlChanges == null || controlChanges.length == 0 || windowNanos <= 0) {
            throw new IllegalArgumentException("A non-empty CC map and positive time window are required");
        }
        for (final int cc : controlChanges) {
            if (cc < 0 || cc > 127 || expected.get(cc)) {
                throw new IllegalArgumentException("CC assignments must be unique seven-bit values");
            }
            expected.set(cc);
        }
        expectedCount = controlChanges.length;
        this.windowNanos = windowNanos;
    }

    boolean accept(final int status, final int data1, final long nowNanos) {
        if ((status & 0xF0) != CONTROL_CHANGE_STATUS
                || (status & MIDI_CHANNEL_MASK) != 0
                || data1 < 0 || data1 > 127 || !expected.get(data1)) {
            return false;
        }
        if (burstStartedAt == Long.MIN_VALUE || nowNanos - burstStartedAt > windowNanos
                || nowNanos < burstStartedAt) {
            received.clear();
            burstStartedAt = nowNanos;
        }
        received.set(data1);
        if (received.cardinality() != expectedCount) {
            return false;
        }
        received.clear();
        burstStartedAt = Long.MIN_VALUE;
        return true;
    }
}
