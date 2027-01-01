// GENERATED COPY of BioBuzzAuto for Blaze validation. Delete after
// Blaze is proven and BioBuzzAuto itself is switched.
package org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.opmodes.auto.runnables;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.util.ElapsedTime;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.BioBot;
import org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.helpers.RobotConfig;
import org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.opmodes.auto.paths.RouteManager;
import org.firstinspires.ftc.teamcode.rustycrabs.common.logging.UnifiedLogger;

import java.util.List;

import dev.nextftc.telemetry.Telemetry;
import dev.nextftc.hardware.lynx.NextLynxModule;
import dev.nextftc.robot.opmode.BlazeBulkReadHook;
import dev.nextftc.robot.opmode.BlazeOpMode;
import dev.nextftc.robot.opmode.NextAutonomous;

@NextAutonomous(name = "BioBuzz Auto - Blaze TEST", group = "Test", preselectTeleop = "BioBuzz TeleOp - Blaze TEST")
public class BlazeBioBuzzAuto extends BlazeOpMode {
    private final BioBot robot;
    private  Follower follower;
    private Command autoRoutine;

    public BlazeBioBuzzAuto(BioBot robot) {
        // NextRobot is completely built and instantiated before NextFTC hands it into OpMode's constructor,
        super(robot, new BlazeBulkReadHook(NextLynxModule.Type.CONTROL_HUB, false));
        this.robot = robot;

        UnifiedLogger.init(telemetry, new ElapsedTime());
        robot.init(true, gamepad1, gamepad2);
        follower = robot.getFollower();

        Scheduler.reset();
    }
    @Override
    public void disabledPeriodic() {
        follower.update();
        if (UnifiedLogger.shouldLog()) {
            UnifiedLogger.driverStatus("Alliance: ", RobotConfig.getAlliance());
            UnifiedLogger.driverStatus("Route selected: ", RobotConfig.getAutoRoute());
            UnifiedLogger.driverStatus("Position: ", RobotConfig.poseString(follower.pose()));
            UnifiedLogger.publish();
        }
    }

    @Override
    public void start() {
        robot.start();
        // Compile all static registered routes after Robot has been stationary
        RouteManager.compileAll(RobotConfig.isAllianceRed, follower.pose());

        List<Path> paths = RouteManager.getRoute(RobotConfig.getAutoRoute());
        if (paths.size() < 4) {
            UnifiedLogger.error("Auto", "Route " + RobotConfig.getAutoRoute()
                    + " has " + paths.size() + " paths, need 4; launch only");
            autoRoutine = robot.launch();
            schedule(autoRoutine);
            return;
        }

        autoRoutine = sequential(
                // Step 0: Leave wall to shooting position is case it's not set correctly
                race(
                        follow(follower, paths.get(0)),
                        waitMs(2000)    // Max 2s to spot
                ),
                // Step 1: shoot preload
                robot.launch(),
                // Step 2: Intake flower or garden
                race(
                        robot.intakeOn(),  // Infinite
                        sequential(
                                race(
                                        follow(follower, paths.get(1)),     // To intake
                                        waitMs(3000)    // Max 2s to spot
                                ),
                                waitMs(1000)    // Wait 2 sec for intake
                        )
                ),
                // Step 3: Go to the opposite Side
                race(
                        follow(follower, paths.get(2)),    // To Shoot
                        waitMs(3000)    // Max 2s to spot
                ),
                // Step 4: Shoot
                robot.launch(),
                // Step 5: Park at loading zone
                follow(follower, paths.get(3))     // To park
        );

        schedule(autoRoutine);    // Schedule the path routine
    }

    @Override
    public void periodic() {
        //follower.update();    // updated in Drivetrain's defaultCommand per loop
        Scheduler.execute();    // The Ivy follow() command finishes when the follower is no longer busy.

        if (UnifiedLogger.shouldLog()) {
            UnifiedLogger.driverStatus("Position: ", RobotConfig.poseString(follower.pose()));
            UnifiedLogger.driverStatus("Follower Mode", follower.mode());
            UnifiedLogger.publish();
        }
    }

    @Override
    public void end() {
        // Don't reset RobotConfig, use it to pass info to TeleOp. Other utilities should be stateless, no cleanup needed
        RobotConfig.lastFinishPose = follower.pose();
        RobotConfig.lastOpModeWasAuto = true;
        robot.end();
        UnifiedLogger.close();
        Scheduler.reset();
    }
}
