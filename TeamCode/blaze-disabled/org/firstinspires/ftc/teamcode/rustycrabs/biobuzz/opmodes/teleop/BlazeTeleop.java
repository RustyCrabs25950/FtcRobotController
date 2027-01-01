// GENERATED COPY of Teleop for Blaze validation. Delete after Blaze
// is proven and Teleop itself is switched; do not edit independently.
package org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.opmodes.teleop;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.BioBot;
import org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.helpers.RobotConfig;
import org.firstinspires.ftc.teamcode.rustycrabs.biobuzz.helpers.ShootingCalculator;
import org.firstinspires.ftc.teamcode.rustycrabs.common.logging.UnifiedLogger;

import dev.nextftc.hardware.lynx.NextLynxModule;
import org.firstinspires.ftc.teamcode.rustycrabs.common.opmode.TeamBlazeOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;
import dev.nextftc.robot.triggers.Trigger;
@NextTeleop(name = "BioBuzz TeleOp - Blaze TEST", group = "Test")
public class BlazeTeleop extends TeamBlazeOpMode {
    private final BioBot robot;
    private final double lastTurretTicksAtEndOfAuto = -999999;
    public BlazeTeleop(BioBot robot) {
        // Equivalent to OpMode init()
        // NextOpModes are constructed AFTER OpMode universe, NextRobot, and hardwareMap, so safe to
        // initialize static and access hardwareMap
        super(robot, NextLynxModule.Type.CONTROL_HUB, false);
        this.robot = robot;

        UnifiedLogger.init(telemetry, new ElapsedTime());
        robot.init(false, gamepad1, gamepad2);
        Scheduler.reset();
    }

    @Override
    public void disabledPeriodic(){
        // Equivalent to OpMode init_loop()

        robot.follower.update();
        if (UnifiedLogger.shouldLog()) {
            UnifiedLogger.driverStatus("Alliance: ", RobotConfig.getAlliance());
            UnifiedLogger.driverStatus("Position: ", RobotConfig.poseString(robot.follower.pose()));
            UnifiedLogger.publish();
        }
    }

    @Override
    public void start() {
        // Run once, after play button clicked, Equivalent to OpMode start()

        Trigger.Companion.getDefaultEventLoop().clear();

        // Schedule all the mechanism daemons
        robot.start();

        // Hook up gamepad event triggered commands
        CommandGamepad gp1 = new CommandGamepad(gamepad1);
        CommandGamepad gp2 = new CommandGamepad(gamepad2);

        /*
         *  Gamepad Assignment
         * Drive - Field Centric:               Gamepad1    Left Stick/Dpad + Right Stick
         * Drive - slow mode:                   Gamepad1    Right Bump
         * Drive - Hold position                Gamepad1    no stick movement to hold
         * Intake -                             Gamepad1    Left Trigger +/- Left Bump
         * Launch -                             Gamepad1    Right Trigger
         *
         * Make Launcher Adjustment:
         * Pollen launcher speed:               Gamepad2    Triangle(Y)/Cross(A)
         * Pollen hood angle:                   Gamepad2    Circle(B)/Square(X)
         * Nectar launcher speed:               Gamepad2    Dpad Up/Down
         * Nectar hood angle:                   Gamepad2    Dpad Right/Left
         * Turret Angle CW/CCW:                 Gamepad2    Right Bump/Left Bump
         *
         * Reset localizer:
         * At field center, facing audience     Gamepad2    Left Trigger + Option/Start
         * At loading corner, facing audience   Gamepad2    Left Trigger + Share/Back
         */

        // Note: can chain .onTrue().onFalse() to have command handle either case

        // -------------- Intake key bindings -------------------
        // 1. When left trigger is pressed AND left bumper is held -> REVERSE
        gp1.leftTrigger().isOver(0.3)
                .and(gp1.leftBumper())
                .whileTrue(robot.getIntake().reverseIntake());
        //.whileTrue(robot.discardOn()).onFalse(robot.discardOff());

        // 2. When left trigger is pressed AND left bumper is NOT held -> FORWARD
        gp1.leftTrigger().isOver(0.3)
                .and(gp1.leftBumper().negate())
                .whileTrue(robot.intakeOn());

        // -------------- Shooting key bindings -------------------
        gp1.rightTrigger().isOver(0.5).whileTrue(robot.launch());

        // -------------- Launcher speed offset key bindings -------------------
        gp2.dpadUp().onTrue(robot.getFlywheelN().deltaUp());
        gp2.dpadDown().onTrue(robot.getFlywheelN().deltaDown());
        gp2.triangle().onTrue(robot.getFlywheelP().deltaUp());    // Y
        gp2.cross().onTrue(robot.getFlywheelP().deltaDown());     // A

        // -------------- Launcher hood offset key bindings -------------------
        gp2.dpadRight().onTrue(robot.getHoodN().deltaUp());
        gp2.dpadLeft().onTrue(robot.getHoodN().deltaDown());
        gp2.circle().onTrue(robot.getHoodP().deltaUp());          // B
        gp2.square().onTrue(robot.getHoodP().deltaDown());        // X

        // -------------- Aiming Angle offset key bindings -------------------
        gp2.leftBumper().onTrue(ShootingCalculator.adjustAimingCCW());
        gp2.rightBumper().onTrue(ShootingCalculator.adjustAimingCW());
    }

    @Override
    public void periodic() {
        // Equivalent to OpMode loop()
        Scheduler.execute();
        UnifiedLogger.publish();
    }
    @Override
    public void end() {
        RobotConfig.lastFinishPose = robot.follower.pose();
        RobotConfig.lastOpModeWasAuto = false;
        robot.end();
        UnifiedLogger.close();
        Scheduler.reset();
    }
}