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
        assertEquals(33, assigned.length);
        assertEquals(assigned.length, unique.size());
        assertTrue(Arrays.stream(assigned).allMatch(cc -> cc >= 0 && cc <= 127));
    }

    @Test
    void physicalButtonNotesAreUniqueAndSevenBit() {
        final int[] assigned = IntStream.concat(
                IntStream.concat(Arrays.stream(MidimixExtension.MUTE),
                        Arrays.stream(MidimixExtension.SOLO)),
                IntStream.concat(Arrays.stream(MidimixExtension.REC_ARM),
                        IntStream.of(MidimixExtension.BANK_LEFT, MidimixExtension.BANK_RIGHT, MidimixExtension.SOLO_MODIFIER)))
                .toArray();
        final Set<Integer> unique = new HashSet<>();
        Arrays.stream(assigned).forEach(unique::add);
        assertEquals(27, assigned.length);
        assertEquals(assigned.length, unique.size());
        assertTrue(Arrays.stream(assigned).allMatch(note -> note >= 0 && note <= 127));
    }

    @Test
    void hardwareMappingDimensionsMatchThePhysicalController() {
        assertEquals(3, MidimixExtension.KNOBS.length);
        assertTrue(Arrays.stream(MidimixExtension.KNOBS).allMatch(row -> row.length == 8));
        assertEquals(8, MidimixExtension.FADERS.length);
        assertEquals(8, MidimixExtension.MUTE.length);
        assertEquals(8, MidimixExtension.SOLO.length);
        assertEquals(8, MidimixExtension.REC_ARM.length);
    }

    @Test
    void encoderRowsKeepTheirDedicatedMusicalRoles() {
        assertEquals(0, MidimixExtension.REMOTE_CONTROLS_ROW);
        assertEquals(1, MidimixExtension.SEND_ROW);
        assertEquals(2, MidimixExtension.PAN_ROW);
        assertArrayEquals(
                new int[]{16, 20, 24, 28, 46, 50, 54, 58},
                MidimixExtension.KNOBS[MidimixExtension.REMOTE_CONTROLS_ROW]);
        assertArrayEquals(
                new int[]{17, 21, 25, 29, 47, 51, 55, 59},
                MidimixExtension.KNOBS[MidimixExtension.SEND_ROW]);
        assertArrayEquals(
                new int[]{18, 22, 26, 30, 48, 52, 56, 60},
                MidimixExtension.KNOBS[MidimixExtension.PAN_ROW]);
    }

    @Test
    void faderAndButtonAssignmentsRemainTheFactoryHardwareContract() {
        assertArrayEquals(new int[]{19, 23, 27, 31, 49, 53, 57, 61},
                MidimixExtension.FADERS);
        assertEquals(62, MidimixExtension.MASTER_FADER);
        assertArrayEquals(new int[]{1, 4, 7, 10, 13, 16, 19, 22},
                MidimixExtension.MUTE);
        assertArrayEquals(new int[]{2, 5, 8, 11, 14, 17, 20, 23},
                MidimixExtension.SOLO);
        assertArrayEquals(new int[]{3, 6, 9, 12, 15, 18, 21, 24},
                MidimixExtension.REC_ARM);
        assertEquals(25, MidimixExtension.BANK_LEFT);
        assertEquals(26, MidimixExtension.BANK_RIGHT);
        assertEquals(27, MidimixExtension.SOLO_MODIFIER);
    }

    @Test
    void ledFeedbackUsesTheFactoryNoteOnVelocityProtocol() {
        assertEquals(0, MidimixExtension.MIDI_CHANNEL);
        assertEquals(127, MidimixExtension.LED_ON_VELOCITY);
        assertEquals(0, MidimixExtension.LED_OFF_VELOCITY);
        assertTrue(MidimixExtension.INVERT_MUTE_LED_FEEDBACK);
        assertArrayEquals(new int[]{1, 4, 7, 10, 13, 16, 19, 22}, MidimixExtension.MUTE);
        assertArrayEquals(new int[]{2, 5, 8, 11, 14, 17, 20, 23}, MidimixExtension.SOLO);
        assertArrayEquals(new int[]{3, 6, 9, 12, 15, 18, 21, 24}, MidimixExtension.REC_ARM);
        assertEquals(25, MidimixExtension.BANK_LEFT);
        assertEquals(26, MidimixExtension.BANK_RIGHT);
    }

    @Test
    void muteLedFeedbackIsTheInverseOfTheTrackMuteState() {
        assertTrue(MidimixExtension.isMuteLedOn(false));
        assertFalse(MidimixExtension.isMuteLedOn(true));
    }

    @Test
    void ledVelocityIsSevenBitAndMatchesTheHardwareProtocol() {
        assertEquals(127, MidimixExtension.ledVelocity(true));
        assertEquals(0, MidimixExtension.ledVelocity(false));
    }
}
