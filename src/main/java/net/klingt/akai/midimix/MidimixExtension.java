package net.klingt.akai.midimix;

import com.bitwig.extension.api.Color;
import com.bitwig.extension.controller.ControllerExtension;
import com.bitwig.extension.controller.api.AbsoluteHardwareKnob;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorRemoteControlsPage;
import com.bitwig.extension.controller.api.HardwareButton;
import com.bitwig.extension.controller.api.HardwareSlider;
import com.bitwig.extension.controller.api.HardwareSurface;
import com.bitwig.extension.controller.api.MidiIn;
import com.bitwig.extension.controller.api.MidiOut;
import com.bitwig.extension.controller.api.OnOffHardwareLight;
import com.bitwig.extension.controller.api.Send;
import com.bitwig.extension.controller.api.Track;
import com.bitwig.extension.controller.api.TrackBank;

import java.util.stream.IntStream;

import static com.bitwig.extension.api.util.midi.ShortMidiMessage.NOTE_ON;
import static java.lang.String.format;

/**
 * Bitwig control surface for the factory MIDI map of the Akai MIDImix.
 *
 * The Mute/Solo virtual buttons intentionally share physical bounds: the
 * MIDImix changes the note emitted by its Mute row while the physical Solo
 * modifier is held. They are separate MIDI layers, not overlapping controls.
 */
public final class MidimixExtension extends ControllerExtension {

    // Factory preset uses MIDI channel 1 (zero-based channel index in Bitwig API).
    static final int MIDI_CHANNEL = 0;

    // Physical encoder rows: preserve row 0 as the dedicated Remote Controls bank.
    static final int REMOTE_CONTROLS_ROW = 0;
    static final int SEND_ROW = 1;
    static final int PAN_ROW = 2;

    static final int[][] KNOBS = new int[][]{
            {16, 20, 24, 28, 46, 50, 54, 58},
            {17, 21, 25, 29, 47, 51, 55, 59},
            {18, 22, 26, 30, 48, 52, 56, 60}
    };
    static final int[] FADERS = new int[]{19, 23, 27, 31, 49, 53, 57, 61};
    static final int MASTER_FADER = 62;
    static final int[] MUTE = new int[]{1, 4, 7, 10, 13, 16, 19, 22};
    static final int[] SOLO = new int[]{2, 5, 8, 11, 14, 17, 20, 23};
    static final int[] REC_ARM = new int[]{3, 6, 9, 12, 15, 18, 21, 24};
    static final int BANK_LEFT = 25;
    static final int BANK_RIGHT = 26;
    // The physical Solo key is a hardware modifier; while held, Mute keys emit SOLO notes.
    static final int SOLO_MODIFIER = 27;

    // MIDImix LED feedback protocol: Note On, velocity 127 = on, 0 = off.
    static final int LED_ON_VELOCITY = 127;
    static final int LED_OFF_VELOCITY = 0;
    // Ableton's factory MIDImix script explicitly inverts Mute LED feedback.
    static final boolean INVERT_MUTE_LED_FEEDBACK = true;

    private HardwareSurface hardwareSurface;

    protected MidimixExtension(final MidimixExtensionDefinition definition, final ControllerHost host) {
        super(definition, host);
    }

    static boolean isMuteLedOn(final boolean trackMuted) {
        return trackMuted != INVERT_MUTE_LED_FEEDBACK;
    }

    static int ledVelocity(final boolean ledOn) {
        return ledOn ? LED_ON_VELOCITY : LED_OFF_VELOCITY;
    }

    private static void sendLedOff(final MidiOut midiOut, final int note) {
        midiOut.sendMidi(NOTE_ON, note, LED_OFF_VELOCITY);
    }

    @Override
    public void init() {
        final ControllerHost host = getHost();
        final MidiIn midiIn = host.getMidiInPort(0);
        final MidiOut midiOut = host.getMidiOutPort(0);
        final Track masterTrack = host.createMasterTrack(0);
        final TrackBank trackBank = host.createMainTrackBank(8, 1, 0);
        final CursorRemoteControlsPage remoteControlsPage = host
                .createCursorTrack("cursor", "midimix-cursor", 0, 0, true)
                .createCursorDevice()
                .createCursorRemoteControlsPage(8);

        hardwareSurface = host.createHardwareSurface();
        hardwareSurface.setPhysicalSize(237, 198);

        // Hardware element positions are relative to the top-left corner.
        IntStream.range(0, 3).forEach(row -> {
            final double yOff = 21.0;
            final double xOff = 12.0;
            final double xDist = 25.0;
            final double yDist = 32.0;

            IntStream.range(0, 8).forEach(col -> {
                final AbsoluteHardwareKnob knob = hardwareSurface.createAbsoluteHardwareKnob(
                        format("KNOB_%d_%d", row, col));
                knob.setBounds(xOff + col * xDist, yOff + row * yDist, 12.0, 12.0);
                knob.setAdjustValueMatcher(midiIn.createAbsoluteCCValueMatcher(MIDI_CHANNEL, KNOBS[row][col]));

                if (row == REMOTE_CONTROLS_ROW) {
                    // Keep the entire first row dedicated to device Remote Controls.
                    knob.setBinding(remoteControlsPage.getParameter(col).value());
                } else {
                    final Track track = trackBank.getItemAt(col);
                    if (row == SEND_ROW) {
                        // Middle row: first send, matching the conventional Live mixer role.
                        final Send send = track.sendBank().getItemAt(0);
                        knob.setBinding(send.value());
                    } else {
                        // Bottom row: pan, adding the useful mixer function without
                        // displacing the dedicated Remote Controls row.
                        knob.setBinding(track.pan());
                    }
                }
            });
        });

        IntStream.range(0, 8).forEach(idx -> {
            final HardwareSlider slider = hardwareSurface.createHardwareSlider(format("SLIDER_%d", idx));
            slider.setLabel(Integer.toString(idx + 1));
            slider.setBounds(8.0 + idx * 25.0, 145.0, 20.0, 50.0);
            slider.setAdjustValueMatcher(midiIn.createAbsoluteCCValueMatcher(MIDI_CHANNEL, FADERS[idx]));
            slider.setBinding(trackBank.getItemAt(idx).volume());
        });

        final HardwareSlider masterSlider = hardwareSurface.createHardwareSlider("MASTER_SLIDER");
        masterSlider.setLabel("MASTER");
        masterSlider.setBounds(208.0, 145.0, 20.0, 50.0);
        masterSlider.setAdjustValueMatcher(midiIn.createAbsoluteCCValueMatcher(MIDI_CHANNEL, MASTER_FADER));
        masterSlider.setBinding(masterTrack.volume());

        final Color red = Color.fromRGB(1.0, 0.0, 0.0);
        final Color yellow = Color.fromRGB(1.0, 1.0, 0.0);

        IntStream.range(0, 8).forEach(idx -> {
            final Track track = trackBank.getItemAt(idx);
            track.arm().markInterested();
            track.mute().markInterested();
            track.solo().markInterested();

            final OnOffHardwareLight muteLight = hardwareSurface.createOnOffHardwareLight(
                    format("MUTE_BUTTON_LIGHT_%d", idx));
            muteLight.setOnColor(yellow);
            muteLight.isOn().setValueSupplier(() -> isMuteLedOn(track.mute().get()));
            muteLight.isOn().onUpdateHardware(state -> midiOut.sendMidi(NOTE_ON, MUTE[idx], ledVelocity(state)));

            final HardwareButton muteButton = hardwareSurface.createHardwareButton(
                    format("MUTE_BUTTON_%d", idx));
            muteButton.setLabel("MUTE");
            muteButton.setBounds(14.0 + idx * 25.0, 116.0, 10.0, 5.0);
            muteButton.setBackgroundLight(muteLight);
            muteButton.pressedAction().setActionMatcher(midiIn.createNoteOnActionMatcher(MIDI_CHANNEL, MUTE[idx]));
            muteButton.pressedAction().setBinding(track.mute().toggleAction());

            final OnOffHardwareLight soloLight = hardwareSurface.createOnOffHardwareLight(
                    format("SOLO_BUTTON_LIGHT_%d", idx));
            soloLight.setOnColor(yellow);
            soloLight.isOn().setValueSupplier(track.solo());
            soloLight.isOn().onUpdateHardware(state -> midiOut.sendMidi(NOTE_ON, SOLO[idx], ledVelocity(state)));

            // This is a second MIDI layer of the same physical Mute button.
            final HardwareButton soloButton = hardwareSurface.createHardwareButton(
                    format("SOLO_BUTTON_%d", idx));
            soloButton.setLabel("SOLO");
            soloButton.setBounds(14.0 + idx * 25.0, 116.0, 10.0, 5.0);
            soloButton.setBackgroundLight(soloLight);
            soloButton.pressedAction().setActionMatcher(midiIn.createNoteOnActionMatcher(MIDI_CHANNEL, SOLO[idx]));
            soloButton.pressedAction().setBinding(track.solo().toggleAction());

            final OnOffHardwareLight recArmLight = hardwareSurface.createOnOffHardwareLight(
                    format("REC-ARM_BUTTON_LIGHT_%d", idx));
            recArmLight.setOnColor(red);
            recArmLight.isOn().setValueSupplier(track.arm());
            recArmLight.isOn().onUpdateHardware(state -> midiOut.sendMidi(NOTE_ON, REC_ARM[idx], ledVelocity(state)));

            final HardwareButton recArmButton = hardwareSurface.createHardwareButton(
                    format("REC-ARM_BUTTON_%d", idx));
            recArmButton.setLabel("REC ARM");
            recArmButton.setBounds(14.0 + idx * 25.0, 132.0, 10.0, 5.0);
            recArmButton.setBackgroundLight(recArmLight);
            recArmButton.pressedAction().setActionMatcher(midiIn.createNoteOnActionMatcher(MIDI_CHANNEL, REC_ARM[idx]));
            recArmButton.pressedAction().setBinding(track.arm().toggleAction());
        });

        final OnOffHardwareLight bankLeftLight = hardwareSurface.createOnOffHardwareLight("BANK-LEFT_LIGHT");
        bankLeftLight.setOnColor(yellow);
        bankLeftLight.isOn().onUpdateHardware(state -> midiOut.sendMidi(NOTE_ON, BANK_LEFT, ledVelocity(state)));

        final HardwareButton bankLeftButton = hardwareSurface.createHardwareButton("BANK-LEFT_BUTTON");
        bankLeftButton.setLabel("BANK LEFT");
        bankLeftButton.setBounds(214.0, 57.0, 10.0, 5.0);
        bankLeftButton.setBackgroundLight(bankLeftLight);
        bankLeftButton.isPressed().markInterested();
        bankLeftLight.isOn().setValueSupplier(() -> bankLeftButton.isPressed().get());
        bankLeftButton.pressedAction().setActionMatcher(midiIn.createNoteOnActionMatcher(MIDI_CHANNEL, BANK_LEFT));
        bankLeftButton.releasedAction().setActionMatcher(midiIn.createNoteOffActionMatcher(MIDI_CHANNEL, BANK_LEFT));
        bankLeftButton.pressedAction().setBinding(trackBank.scrollPageBackwardsAction());

        final OnOffHardwareLight bankRightLight = hardwareSurface.createOnOffHardwareLight("BANK-RIGHT_LIGHT");
        bankRightLight.setOnColor(yellow);
        bankRightLight.isOn().onUpdateHardware(state -> midiOut.sendMidi(NOTE_ON, BANK_RIGHT, ledVelocity(state)));

        final HardwareButton bankRightButton = hardwareSurface.createHardwareButton("BANK-RIGHT_BUTTON");
        bankRightButton.setLabel("BANK RIGHT");
        bankRightButton.setBounds(214.0, 89.0, 10.0, 5.0);
        bankRightButton.setBackgroundLight(bankRightLight);
        bankRightButton.isPressed().markInterested();
        bankRightLight.isOn().setValueSupplier(() -> bankRightButton.isPressed().get());
        bankRightButton.pressedAction().setActionMatcher(midiIn.createNoteOnActionMatcher(MIDI_CHANNEL, BANK_RIGHT));
        bankRightButton.releasedAction().setActionMatcher(midiIn.createNoteOffActionMatcher(MIDI_CHANNEL, BANK_RIGHT));
        bankRightButton.pressedAction().setBinding(trackBank.scrollPageForwardsAction());

        // The hardware Solo key is a modifier; Mute controls emit the alternate SOLO notes.
        host.showPopupNotification("Akai MIDImix initialized");
    }

    @Override
    public void exit() {
        // Explicitly clear every feedback LED so a stopped/reloaded extension
        // cannot leave the controller showing stale track or bank states.
        final MidiOut midiOut = getHost().getMidiOutPort(0);
        for (final int note : MUTE) {
            sendLedOff(midiOut, note);
        }
        for (final int note : SOLO) {
            sendLedOff(midiOut, note);
        }
        for (final int note : REC_ARM) {
            sendLedOff(midiOut, note);
        }
        sendLedOff(midiOut, BANK_LEFT);
        sendLedOff(midiOut, BANK_RIGHT);
        hardwareSurface = null;
    }

    @Override
    public void flush() {
        if (hardwareSurface != null) {
            hardwareSurface.updateHardware();
        }
    }
}
