package org.firstinspires.ftc.teamcode;
import com.pedropathing.geometry.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.subsystems.Triggers;

import java.util.LinkedHashMap;

public class RobotController {
    private static Drivetrain drivetrain;
    private static Intake intake;
    private static Transfer transfer;
    private static Shooter shooter;
    private static Triggers triggers;

    public static int SHOOTER_POWER_L = 80;
    public static int SHOOTER_POWER_R = 80;

    public static Pose autonomousEndPose = new Pose(0, 0, Math.toRadians(0));
    private static boolean transferStopOverriden = false;
    private RobotController() {}

    public static void init(HardwareMap hardwareMap) {
        drivetrain = new Drivetrain(hardwareMap);
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        shooter = new Shooter(hardwareMap);
        triggers = new Triggers(hardwareMap);
    }

    public static void update(){
        if (!triggers.areInTerminalPosition()){
            transfer.stop();
            transferStopOverriden = true;
        } else if (triggers.areInTerminalPosition() && transferStopOverriden) {
            transfer.start();
            transferStopOverriden = false;
        }
    }
    public static void drive(double y, double x, double turn) {
        drivetrain.drive(y, x, turn);
    }

    public static void changeTransInRunningMode(int runningMode) {
        if (intake.getRunningMode() != runningMode) {
            intake.setRunningMode(runningMode);
            if (runningMode == 1){
                if (!triggers.areInTerminalPosition()) {
                    transfer.start();
                } else {
                    transferStopOverriden = true;
                }
            } else {
                transfer.stop();
                transferStopOverriden = false;
            }
        }
        else {
            intake.stop();
            transfer.stop();
        }
    }

    public static void startShooter() {
        shooter.setLeftAcceleration(SHOOTER_POWER_L);
        shooter.setRightAcceleration(SHOOTER_POWER_R);
    }
    public static void stopShooter() {
        shooter.setLeftAcceleration(0);
        shooter.setRightAcceleration(0);
    }

    public static void openTriggers() {
        triggers.openTriggers();

    }

    public static void closeTriggers() {
        triggers.closeTriggers();
    }

    public static void changeLeftAcceleration(int step) {
        shooter.accelerateLeft(step);
    }
    public static void changeRightAcceleration(int step) {
        shooter.accelerateRight(step);
    }

    public static LinkedHashMap<String, Object> getTelemetry() {
        LinkedHashMap<String, Object> result = new LinkedHashMap<>();
        result.putAll(drivetrain.getTelemetry());
        result.putAll(intake.getTelemetry());
        result.putAll(transfer.getTelemetry());
        result.putAll(shooter.getTelemetry());
        result.putAll(triggers.getTelemetry());
        return result;
    }

    public static void stop() {
        drivetrain.stop();
        intake.stop();
        transfer.stop();
        shooter.stop();
    }
}
