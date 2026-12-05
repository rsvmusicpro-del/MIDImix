package net.klingt.akai.midimix;

import com.bitwig.extension.api.PlatformType;
import com.bitwig.extension.controller.AutoDetectionMidiPortNamesList;
import com.bitwig.extension.controller.ControllerExtensionDefinition;
import com.bitwig.extension.controller.api.ControllerHost;

import java.util.UUID;

import static net.klingt.Constants.VERSION;

public final class MidimixExtensionDefinition extends ControllerExtensionDefinition {
    private static final UUID DRIVER_ID = UUID.fromString("9c561b6b-31bf-401c-aa86-a4a576a13f95");

    @Override
    public String getName() {
        return "Akai MIDImix";
    }

    @Override
    public String getAuthor() {
        return "MIDImix community extension (derived from klingt.net)";
    }

    @Override
    public String getVersion() {
        return VERSION;
    }

    @Override
    public UUID getId() {
        return DRIVER_ID;
    }

    @Override
    public String getHardwareVendor() {
        return "Akai";
    }

    @Override
    public String getHardwareModel() {
        return "MIDImix";
    }

    @Override
    public int getRequiredAPIVersion() {
        // Keep the API floor aligned with the API contract used by this driver.
        return 10;
    }

    @Override
    public int getNumMidiInPorts() {
        return 1;
    }

    @Override
    public int getNumMidiOutPorts() {
        return 1;
    }

    @Override
    public void listAutoDetectionMidiPortNames(
            final AutoDetectionMidiPortNamesList portList,
            final PlatformType platformType) {
        switch (platformType) {
            case MAC:
            case WINDOWS:
                portList.add(new String[]{"MIDI Mix"}, new String[]{"MIDI Mix"});
                break;
            case LINUX:
                portList.add(new String[]{"MIDI Mix MIDI 1"}, new String[]{"MIDI Mix MIDI 1"});
                break;
            default:
                // No known MIDImix port naming convention for this platform.
                break;
        }
    }

    @Override
    public MidimixExtension createInstance(final ControllerHost host) {
        return new MidimixExtension(this, host);
    }
}
