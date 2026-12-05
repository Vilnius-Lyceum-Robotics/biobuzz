package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.DriverHubCLIMenu;
import org.firstinspires.ftc.teamcode.RobotController;
import org.firstinspires.ftc.teamcode.pedoPathing.Constants;

import java.util.Map;

@Autonomous(name = "BiobuzzAutoRight", preselectTeleOp = "BiobuzzTeleOp")
public class BiobuzzAutoRight extends OpMode {
    private Follower follower;

    private final Pose startPose = new Pose(0, 0, Math.toRadians(0));
    private final Pose targetPose = new Pose(9, 49, Math.toRadians(0));
    private final Pose parkPose = new Pose(14, 2, Math.toRadians(0));

    private final ElapsedTime timer = new ElapsedTime();

    DriverHubCLIMenu[] initMenus = {
            new DriverHubCLIMenu.Builder().caption("Left shooter").choices("1", "2", "3").build(),
            new DriverHubCLIMenu.Builder().caption("Right shooter").choices("1", "2", "3").build()
    };

    public void populateTelemetry(String[] lines) {
        for (String line : lines) {
            telemetry.addLine(line);
        }
    }
    public void populateTelemetry(Map<String, Object> data) {
        for (String key : data.keySet()) {
            telemetry.addData(key, data.get(key));
        }
    }

    private int selectedTuneMode = 0;

    private enum AutoState {
        WAITING,
        DRIVE_TO_POS,
        SWITCH_ON_ENGINES,
        SWITCH_ON_INTAKE,
        SHOOT,
        DRIVE_TO_PARK,
        DONE
    }

    private AutoState state = AutoState.WAITING;

    private PathChain path, parkPath;

    @Override
    public void init() {
        // Create Pedro follower
        follower = Constants.createFollower(hardwareMap);

        // Tell Pedro where the robot physically starts
        follower.setStartingPose(startPose);

        // Create a straight-line path
        path = follower.pathBuilder()
                .addPath(new BezierLine(startPose, targetPose))
                .setConstantHeadingInterpolation(
                        startPose.getHeading()
                )
                .build();

        parkPath = follower.pathBuilder()
                .addPath(new BezierLine(targetPose, parkPose))
                .setConstantHeadingInterpolation(
                        targetPose.getHeading()
                )
                .build();

        RobotController.init(hardwareMap);

        timer.reset();
    }

    @Override
    public void start() {
        timer.reset();
        RobotController.SHOOTER_POWER_L = tuneModes[1].value;
        RobotController.SHOOTER_POWER_R = tuneModes[2].value;
    }

    @Override
    public void init_loop() {
        for (DriverHubCLIMenu initMenu : initMenus) {
            populateTelemetry(initMenu.getTelemetry());
            telemetry.update();

            if (gamepad1.dpadUpWasPressed()){
                initMenu.selectPrevious();
            } else if (gamepad1.dpadDownWasPressed()){
                initMenu.selectNext();
            } else if (gamepad1.crossWasPressed()) {
                initMenu.confirm();
                break;
            }
        }

        if (gamepad1.dpadDownWasPressed()) {
            changeTuneValue(-1);
        }
        if (gamepad1.dpadUpWasPressed()) {
            changeTuneValue(1);
        }
        if (gamepad1.dpadLeftWasPressed()) {
            changeTuneValue(-10);
        }
        if (gamepad1.dpadRightWasPressed()) {
            changeTuneValue(10);
        }
        if (gamepad1.leftTriggerWasPressed()) {
            selectedTuneMode = (selectedTuneMode-1+tuneModes.length)%tuneModes.length;
        }
        if (gamepad1.rightTriggerWasPressed()) {
            selectedTuneMode = (selectedTuneMode+1)%tuneModes.length;
        }
    }

    @Override
    public void loop() {
        // This MUST be called continuously
        follower.update();

        telemetry.addData("X", follower.getPose().getX());
        telemetry.addData("Y", follower.getPose().getY());
        telemetry.addData(
                "Heading",
                Math.toDegrees(follower.getPose().getHeading())
        );
        telemetry.addData("Busy", follower.isBusy());
        telemetry.addData("State", state.name());
        telemetry.addData("State timer", String.format("%.2f s", timer.seconds()));
        telemetry.update();

        switch (state) {
            case WAITING:
                if (timer.seconds() >= tuneModes[0].value) {
                    follower.followPath(path);
                    state = AutoState.DRIVE_TO_POS;
                    timer.reset();
                }
                break;
            case DRIVE_TO_POS:
                if (!follower.isBusy()) {
                    RobotController.changeLeftAcceleration(RobotController.SHOOTER_POWER_L);
                    RobotController.changeRightAcceleration(RobotController.SHOOTER_POWER_R);
                    state = AutoState.SWITCH_ON_ENGINES;
                    timer.reset();
                }
                break;
            case SWITCH_ON_ENGINES:
                if (timer.seconds() >= 2) {
                    RobotController.changeTransInRunningMode(1);
                    state = AutoState.SWITCH_ON_INTAKE;
                    timer.reset();
                }
                break;
            case SWITCH_ON_INTAKE:
                if (timer.seconds() >= 1) {
                    RobotController.openShooter();
                    state = AutoState.SHOOT;
                    timer.reset();
                }
                break;
            case SHOOT:
                if (timer.seconds() >= 5) {
                    RobotController.closeShooter();
                    RobotController.changeTransInRunningMode(1);
                    RobotController.changeLeftAcceleration(-200);
                    RobotController.changeRightAcceleration(-200);
                    if (tuneModes[3].value == 1) {
                        state = AutoState.DRIVE_TO_PARK;
                        follower.followPath(parkPath);
                    } else {
                        state = AutoState.DONE;
                    }
                    timer.reset();
                }
                break;
            case DRIVE_TO_PARK:
                if (!follower.isBusy()) {
                    state = AutoState.DONE;
                    timer.reset();
                }
                break;
        }
    }
}
