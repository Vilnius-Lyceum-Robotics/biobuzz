package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.LinkedHashMap;

public class Shooter {
    private final DcMotorEx MOTOR_R;
    private final DcMotorEx MOTOR_L;

    private int currentLeftSpeedState;
    private int currentRightSpeedState;
    private final double MAX_L_POWER = 1.0; // big balls
    private final double MAX_R_POWER = 1.0; // small balls
    private final int SPEED_STATES_NUM = 100;

    public Shooter (HardwareMap hardwareMap) {
        MOTOR_R = hardwareMap.get(DcMotorEx.class, "shooterRight");
        MOTOR_L = hardwareMap.get(DcMotorEx.class, "shooterLeft");
        MOTOR_R.setDirection(DcMotorEx.Direction.FORWARD);
        MOTOR_L.setDirection(DcMotorEx.Direction.FORWARD);

        currentLeftSpeedState = 0;
        currentRightSpeedState = 0;
    }

    public LinkedHashMap<String, Object> getTelemetry() {
        LinkedHashMap<String, Object> result = new LinkedHashMap<>();
        result.put("Shooter", String.format("L (%.0f), R (%.0f)", 100*MOTOR_L.getPower(), 100*MOTOR_R.getPower()));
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

    public void stop() {
        currentLeftSpeedState = 0;
        currentRightSpeedState = 0;
        MOTOR_R.setPower(0);
        MOTOR_L.setPower(0);
    }
}
