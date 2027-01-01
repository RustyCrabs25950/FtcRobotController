package org.firstinspires.ftc.teamcode.rustycrabs.common.opmode;

import dev.anygeneric.blazeftc.BlazeDummyPlug;
import dev.anygeneric.blazeftc.BlazeLoadAccess;
import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.lynx.NextLynxModule;
import dev.nextftc.robot.NextRobot;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.OpModeHook;

/**
 * Replacement for NextFTC BlazeOpMode + internal BlazeHook, needed
 * because Blaze 0.1.68x made BlazeFTC.load()/run() package-private
 * and NextFTC 0.4.0's BlazeHook/BlazeBulkReadHook crash with
 * IllegalAccessError. Extends NextOpMode directly so the scanner
 * does not add the broken internal BlazeHook; lifecycle replicated
 * here via BlazeLoadAccess (same-package shim).
 * Delete when upstream pairing is fixed.
 */
public abstract class TeamBlazeOpMode extends NextOpMode {

    public TeamBlazeOpMode(NextRobot robot, NextLynxModule.Type hub, boolean fastMode) {
        super(robot, new LifecycleHook(), new TeamBlazeBulkReadHook(hub, fastMode));
        RobotController.setBlazeEnabled(true);
    }

    public void onControlHubBulkData() {}
    public void onExpansionHubBulkData() {}
    public void onLocalizationData() {}

    private static class LifecycleHook implements OpModeHook {
        @Override
        public void afterConstruction(NextOpMode opMode) {
            BlazeDummyPlug.initializeBlazeFTC(RobotController.hardwareMap());
        }

        @Override
        public void beforeStart() {
            BlazeLoadAccess.run(0);
        }

        @Override
        public void afterEnd() {
            BlazeDummyPlug.closeBlazeFTC();
            RobotController.setBlazeEnabled(false);
        }
    }
}
