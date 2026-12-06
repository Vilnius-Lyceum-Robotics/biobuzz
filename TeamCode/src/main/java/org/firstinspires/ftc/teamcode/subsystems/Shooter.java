package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.LinkedHashMap;

public class Shooter {
    private final DcMotorEx MOTOR_R;
    private final DcMotorEx MOTOR_L;

    private final Servo TRIGGER_R;
    private final Servo TRIGGER_L;

    private int currentLeftSpeedState;
    private int currentRightSpeedState;
    private boolean triggerState;
    private final double MAX_L_POWER = 1.0; // big balls
    private final double MAX_R_POWER = 1.0; // small balls
    private final int SPEED_STATES_NUM = 100;
    private final double TRIGGER_L_RANGE = 0.37;
    private final double TRIGGER_R_RANGE = 0.43;

    public Shooter (HardwareMap hardwareMap) {
        MOTOR_R = hardwareMap.get(DcMotorEx.class, "shooterRight");
        MOTOR_L = hardwareMap.get(DcMotorEx.class, "shooterLeft");
        MOTOR_R.setDirection(DcMotorEx.Direction.FORWARD);
        MOTOR_L.setDirection(DcMotorEx.Direction.FORWARD);

        TRIGGER_R = hardwareMap.get(Servo.class, "servoRight");
        TRIGGER_L = hardwareMap.get(Servo.class, "servoLeft");
        TRIGGER_R.setDirection(Servo.Direction.FORWARD);
        TRIGGER_L.setDirection(Servo.Direction.REVERSE);
        TRIGGER_R.scaleRange(0.5, 0.8);
        TRIGGER_L.scaleRange(0.2, 0.5);

        closeTriggers();

        currentLeftSpeedState = 0;
        currentRightSpeedState = 0;
    }

    public LinkedHashMap<String, Object> getTelemetry() {
        LinkedHashMap<String, Object> result = new LinkedHashMap<>();
        result.put("Shooter", String.format("L (%.0f), R (%.0f)", 100*MOTOR_L.getPower(), 100*MOTOR_R.getPower()));
        result.put("Trigger", (triggerState ? "Closed" : "Open"));
        return result;
    }
    private double calculateLeftMotorPower() {
        return MAX_L_POWER * (double) currentLeftSpeedState / SPEED_STATES_NUM;
    }
    private double calculateRightMotorPower() {
        return MAX_R_POWER * (double) currentRightSpeedState / SPEED_STATES_NUM;
    }
    private void setLeftPower(double power) {
        MOTOR_L.setPower(power);
    }
    private void setRightPower(double power) {
        MOTOR_R.setPower(power);
    }

    public void accelerateRight(int step) {
        currentRightSpeedState = Math.max(0, Math.min(SPEED_STATES_NUM, currentRightSpeedState+step));

        setRightPower(calculateRightMotorPower());
    }
    public void accelerateRight() {
        accelerateRight(1);
    }
    public void accelerateLeft(int step) {
        currentLeftSpeedState = Math.max(0, Math.min(SPEED_STATES_NUM, currentLeftSpeedState+step));
        setLeftPower(calculateLeftMotorPower());
    }
    public void accelerateLeft() {
        accelerateLeft(1);
    }
    public void decelerateRight() {
        accelerateRight(-1);
    }
    public void decelerateLeft() {
        accelerateLeft(-1);
    }

    public void setLeftAcceleration(int value) {
        currentLeftSpeedState = Math.max(0, Math.min(SPEED_STATES_NUM, value));
        setLeftPower(calculateLeftMotorPower());
    }
    public void setRightAcceleration(int value) {
        currentRightSpeedState = Math.max(0, Math.min(SPEED_STATES_NUM, value));
        setRightPower(calculateRightMotorPower());
    }

    public void accelerate() {
        accelerateLeft();
        accelerateRight();
    }

    public void decelerate() {
        decelerateLeft();
        decelerateRight();
    }

    public void openTriggers() {
        TRIGGER_R.setPosition(0);
        TRIGGER_L.setPosition(0);
        triggerState = false;
    }

    public void closeTriggers() {
        TRIGGER_R.setPosition(TRIGGER_R_RANGE);
        TRIGGER_L.setPosition(TRIGGER_L_RANGE);
        triggerState = true;
    }

    public void stop() {
        openTriggers();
        currentLeftSpeedState = 0;
        currentRightSpeedState = 0;
        MOTOR_R.setPower(0);
        MOTOR_L.setPower(0);
    }
}
