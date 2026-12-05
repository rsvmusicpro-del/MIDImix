package net.klingt.akai.midimix;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

final class MidimixExtensionContractTest {

    @Test
    void allContinuousControllerAssignmentsAreUniqueAndSevenBit() {
        final int[] assigned = IntStream.concat(
                Arrays.stream(MidimixExtension.KNOBS).flatMapToInt(Arrays::stream),
                IntStream.concat(Arrays.stream(MidimixExtension.FADERS),
                        IntStream.of(MidimixExtension.MASTER_FADER)))
                .toArray();
        final Set<Integer> unique = new HashSet<>();
        Arrays.stream(assigned).forEach(unique::add);

        assertEquals(33, assigned.length, "24 knobs + 8 track faders + master fader");
        assertEquals(assigned.length, unique.size(), "A CC must not control two hardware elements");
        assertTrue(Arrays.stream(assigned).allMatch(cc -> cc >= 0 && cc <= 127));
    }

    @Test
    void physicalButtonNotesAreUniqueAndSevenBit() {
        final int[] assigned = IntStream.concat(
                IntStream.concat(Arrays.stream(MidimixExtension.MUTE),
                        Arrays.stream(MidimixExtension.SOLO)),
                IntStream.concat(IntStream.concat(Arrays.stream(MidimixExtension.REC_ARM),
                                IntStream.of(MidimixExtension.BANK_LEFT)),
                        IntStream.of(MidimixExtension.BANK_RIGHT)))
                .toArray();
        final Set<Integer> unique = new HashSet<>();
        Arrays.stream(assigned).forEach(unique::add);

        assertEquals(26, assigned.length, "24 track buttons + 2 bank buttons");
        assertEquals(assigned.length, unique.size(), "A note must not trigger two actions");
        assertTrue(Arrays.stream(assigned).allMatch(note -> note >= 0 && note <= 127));
    }

    @Test
    void hardwareMappingDimensionsMatchThePhysicalController() {
        assertEquals(3, MidimixExtension.KNOBS.length, "Three rows of eight knobs");
        assertTrue(Arrays.stream(MidimixExtension.KNOBS).allMatch(row -> row.length == 8));
        assertEquals(8, MidimixExtension.FADERS.length);
        assertEquals(8, MidimixExtension.MUTE.length);
        assertEquals(8, MidimixExtension.SOLO.length);
        assertEquals(8, MidimixExtension.REC_ARM.length);
    }
}


    @Test
    void sendAllDetectorRequiresCompleteRapidCcSnapshot() {
        final int[] controls = IntStream.concat(
                Arrays.stream(MidimixExtension.KNOBS).flatMapToInt(Arrays::stream),
                IntStream.concat(Arrays.stream(MidimixExtension.FADERS),
                        IntStream.of(MidimixExtension.MASTER_FADER))).toArray();
        final SendAllDetector detector = new SendAllDetector(controls, 150_000_000L);
        for (int i = 0; i < controls.length - 1; i++) {
            assertFalse(detector.accept(0xB0, controls[i], i * 1_000_000L));
        }
        assertTrue(detector.accept(0xB0, controls[controls.length - 1],
                (controls.length - 1) * 1_000_000L));
        assertFalse(detector.accept(0xB0, controls[0], 40_000_000L),
                "A single post-trigger CC must not retrigger page navigation");
    }

    @Test
    void sendAllDetectorRejectsPartialSlowOrWrongChannelInput() {
        final SendAllDetector detector = new SendAllDetector(new int[]{16, 20, 24}, 100L);
        assertFalse(detector.accept(0xB1, 16, 0L));
        assertFalse(detector.accept(0xB0, 16, 0L));
        assertFalse(detector.accept(0xB0, 20, 101L),
                "A burst outside the time window must restart");
        assertFalse(detector.accept(0xB0, 24, 102L));
    }

    @Test
    void sendAllDetectorRejectsInvalidOrDuplicateMaps() {
        assertThrows(IllegalArgumentException.class,
                () -> new SendAllDetector(new int[]{16, 16}, 100L));
        assertThrows(IllegalArgumentException.class,
                () -> new SendAllDetector(new int[]{128}, 100L));
    }
}
