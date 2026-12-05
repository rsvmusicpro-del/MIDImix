package net.klingt.akai.midimix;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

final class MidimixExtensionContractTest {

    private static int[] flatten(final int[][] values) {
        return Arrays.stream(values).flatMapToInt(Arrays::stream).toArray();
    }

    private static void assertUniqueSevenBit(final int[] values, final String label) {
        final Set<Integer> unique = new HashSet<>();
        Arrays.stream(values).forEach(unique::add);
        assertEquals(values.length, unique.size(), label + " must not contain duplicates");
        assertTrue(Arrays.stream(values).allMatch(value -> value >= 0 && value <= 127),
                label + " must use seven-bit MIDI values");
    }

    @Test
    void factoryContinuousControllerAssignmentsStayCompatible() {
        assertArrayEquals(new int[][]{
                {16, 20, 24, 28, 46, 50, 54, 58},
                {17, 21, 25, 29, 47, 51, 55, 59},
                {18, 22, 26, 30, 48, 52, 56, 60}
        }, MidimixExtension.KNOBS);
        assertArrayEquals(new int[]{19, 23, 27, 31, 49, 53, 57, 61},
                MidimixExtension.FADERS);
        assertEquals(62, MidimixExtension.MASTER_FADER);

        final int[] assigned = IntStream.concat(
                Arrays.stream(flatten(MidimixExtension.KNOBS)),
                IntStream.concat(Arrays.stream(MidimixExtension.FADERS),
                        IntStream.of(MidimixExtension.MASTER_FADER)))
                .toArray();
        assertEquals(33, assigned.length, "24 knobs + 8 track faders + master fader");
        assertUniqueSevenBit(assigned, "Continuous controller assignments");
    }

    @Test
    void buttonNotesStayCompatibleAndDoNotOverlap() {
        assertArrayEquals(new int[]{1, 4, 7, 10, 13, 16, 19, 22}, MidimixExtension.MUTE);
        assertArrayEquals(new int[]{2, 5, 8, 11, 14, 17, 20, 23}, MidimixExtension.SOLO);
        assertArrayEquals(new int[]{3, 6, 9, 12, 15, 18, 21, 24}, MidimixExtension.REC_ARM);
        assertEquals(25, MidimixExtension.BANK_LEFT);
        assertEquals(26, MidimixExtension.BANK_RIGHT);

        final int[] assigned = IntStream.concat(
                IntStream.concat(Arrays.stream(MidimixExtension.MUTE),
                        Arrays.stream(MidimixExtension.SOLO)),
                IntStream.concat(IntStream.concat(Arrays.stream(MidimixExtension.REC_ARM),
                                IntStream.of(MidimixExtension.BANK_LEFT)),
                        IntStream.of(MidimixExtension.BANK_RIGHT)))
                .toArray();
        assertEquals(26, assigned.length, "24 track button-layer notes + 2 bank notes");
        assertUniqueSevenBit(assigned, "Button note assignments");
    }

    @Test
    void physicalMappingDimensionsAndRemoteControlPriorityStayFixed() {
        assertEquals(3, MidimixExtension.KNOBS.length, "Three rows of eight knobs");
        assertTrue(Arrays.stream(MidimixExtension.KNOBS).allMatch(row -> row.length == 8));
        assertEquals(8, MidimixExtension.FADERS.length);
        assertEquals(8, MidimixExtension.MUTE.length);
        assertEquals(8, MidimixExtension.SOLO.length);
        assertEquals(8, MidimixExtension.REC_ARM.length);

        // The top physical row is the dedicated Remote Controls row.
        assertArrayEquals(new int[]{16, 20, 24, 28, 46, 50, 54, 58},
                MidimixExtension.KNOBS[0]);
    }
}
