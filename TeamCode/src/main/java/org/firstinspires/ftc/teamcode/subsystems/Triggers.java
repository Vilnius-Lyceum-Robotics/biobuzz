package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.LinkedHashMap;

public class Triggers {
    private final Servo TRIGGER_R;
    private final Servo TRIGGER_L;
    public boolean areClosed;
    private final double TRIGGER_L_RANGE = 0.37;
    private final double TRIGGER_R_RANGE = 0.43;

    public Triggers(HardwareMap hardwareMap) {
        TRIGGER_R = hardwareMap.get(Servo.class, "servoRight");
        TRIGGER_L = hardwareMap.get(Servo.class, "servoLeft");
        TRIGGER_R.setDirection(Servo.Direction.FORWARD);
        TRIGGER_L.setDirection(Servo.Direction.REVERSE);
        TRIGGER_R.scaleRange(0.5, 0.8);
        TRIGGER_L.scaleRange(0.2, 0.5);

        closeTriggers();
    }

    public LinkedHashMap<String, Object> getTelemetry() {
        LinkedHashMap<String, Object> result = new LinkedHashMap<>();
        result.put("Triggers", (areClosed ? "Closed" : "Open"));
        return result;
    }

    public void openTriggers() {
        TRIGGER_R.setPosition(0);
        TRIGGER_L.setPosition(0);
        areClosed = false;
    }

    public void closeTriggers() {
        TRIGGER_R.setPosition(TRIGGER_R_RANGE);
        TRIGGER_L.setPosition(TRIGGER_L_RANGE);
        areClosed = true;
    }

    public boolean areInTerminalPosition() {
        return (TRIGGER_L.getPosition() == TRIGGER_L_RANGE && TRIGGER_R.getPosition() == TRIGGER_R_RANGE
                || TRIGGER_L.getPosition() == 0 && TRIGGER_R.getPosition() == 0);
    }

    public void stop() {
        openTriggers();
    }
}
