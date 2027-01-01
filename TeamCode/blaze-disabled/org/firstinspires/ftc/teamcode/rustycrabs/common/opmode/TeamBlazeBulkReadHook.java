package org.firstinspires.ftc.teamcode.rustycrabs.common.opmode;

import dev.anygeneric.blazeftc.BlazeDummyPlug;
import dev.anygeneric.blazeftc.BlazeLoadAccess;
import dev.anygeneric.blazeftc.Hub;
import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.lynx.NextLynxModule;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.OpModeHook;

/**
 * Copy of NextFTC 0.4.0 BlazeBulkReadHook (BSD-3, NextFTC Team),
 * with BlazeFTC.load() routed through BlazeLoadAccess because load()
 * is package-private in Blaze 0.1.68x and the library hook crashes
 * with IllegalAccessError. Lifecycle (initialize/run/close) is still
 * handled by NextFTC's internal BlazeHook for BlazeOpModes.
 * Delete when upstream pairing is fixed; use library hook again.
 */
public class TeamBlazeBulkReadHook implements OpModeHook {

    private final NextLynxModule.Type hub;
    private final boolean fastMode;

    public TeamBlazeBulkReadHook(NextLynxModule.Type hub, boolean fastMode) {
        this.hub = hub;
        this.fastMode = fastMode;
    }

    @Override
    public void afterConstruction(NextOpMode opMode) {
        if (!(opMode instanceof TeamBlazeOpMode)) {
            return;
        }
        BlazeLoadAccess.load();
        Hub blazeHub = hub == NextLynxModule.Type.CONTROL_HUB
                ? Hub.CtrlHub : Hub.ExHub;
        int packets = fastMode ? 2 : 1;
        BlazeDummyPlug.engageBulkReadAcceleration(
                RobotController.hardwareMap(), blazeHub, packets,
                () -> {
                    if (blazeHub == Hub.CtrlHub) {
                        ((TeamBlazeOpMode) opMode).onControlHubBulkData();
                    } else {
                        ((TeamBlazeOpMode) opMode).onExpansionHubBulkData();
                    }
                    return kotlin.Unit.INSTANCE;
                });
    }
}
