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
import org.opencv.core.Mat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;

class AutoStage {
    private enum StageType {
        WAIT,
        DRIVE,
        SHOOT
    }

    private enum StageState {
        TYPE,
        PARAMS,
        INIT,
        RUNNING,
        DONE
    }

    private final AutoPose[] poses = {
            new AutoPose("L2", new Pose(23, 95, Math.toRadians(148))),
            new AutoPose("L1", new Pose(21, 77, Math.toRadians(180))),
            new AutoPose("R1", new Pose(21, 53, Math.toRadians(180))),
            new AutoPose("R2", new Pose(23, 34, Math.toRadians(-148))),
            new AutoPose("PARK", new Pose(14, 2, Math.toRadians(0)))
    };

    private StageState state = StageState.TYPE;

    private StageType type;
    public Pose targetPose;
    private PathChain targetPath;

    private int waitTime = 0;

    private final ElapsedTime timer = new ElapsedTime();

    public AutoStage() {
        return;
    }

    public AutoStage(String stageType) {
        type = StageType.valueOf(stageType);
    }

    private final DriverHubCLIMenu typeMenu = new DriverHubCLIMenu.Builder().caption("Action").choices(Stream.of(StageType.values()).map(StageType::name).toArray(String[]::new)).build();
    private DriverHubCLIMenu paramsMenu = null;

    public boolean created() {
        return state != StageState.TYPE && state != StageState.PARAMS;
    }

    public String[] getTelemetry() {
        switch (state) {
            case TYPE:
                return typeMenu.getTelemetry();
            case PARAMS:
                if (paramsMenu != null) return paramsMenu.getTelemetry();
                break;
            case RUNNING:
                // TODO: add more details
                return new String[] {type.name(), timer.toString()};
            default:
                break;
        }
        return null;
    }

    public String getName() {
        switch (type) {
            case WAIT:
                return String.format("WAIT for %d s", waitTime);
            case DRIVE:
                return String.format("DRIVE to %s", paramsMenu.choices[paramsMenu.confirmed]);
            case SHOOT:
                return "SHOOT";
            default:
                break;
        }
        return "unknown stage";
    }

    public double getSeconds() {
        return timer.seconds();
    }

    void selectPrevious() {
        switch (state) {
            case TYPE:
                typeMenu.selectPrevious();
                break;
            case PARAMS:
                if (paramsMenu != null) paramsMenu.selectPrevious();
                break;
            default:
                break;
        }
    }
    void selectNext() {
        switch (state) {
            case TYPE:
                typeMenu.selectNext();
                break;
            case PARAMS:
                if (paramsMenu != null) paramsMenu.selectNext();
                break;
            default:
                break;
        }
    }
    void confirm() {
        switch (state) {
            case TYPE:
                typeMenu.confirm();
                type = StageType.valueOf(typeMenu.choices[typeMenu.confirmed]);
                if (type == StageType.SHOOT) {
                    state = StageState.INIT;
                } else {
                    state = StageState.PARAMS;
                    if (type == StageType.DRIVE) {
                        paramsMenu = new DriverHubCLIMenu.Builder().caption("Position").choices(Arrays.stream(poses).map(p -> p.key).toArray(String[]::new)).build();
                    }
                    if (type == StageType.WAIT) {
                        paramsMenu = new DriverHubCLIMenu.Builder().caption("Time").range(0, 25).build();
                    }
                }
                break;
            case PARAMS:
                state = StageState.INIT;
                if (paramsMenu == null) break;
                paramsMenu.confirm();

                if (type == StageType.DRIVE) {
                    targetPose = poses[paramsMenu.confirmed].pose;
                }
                if (type == StageType.WAIT) {
                    waitTime = paramsMenu.confirmed;
                }

                break;
            default:
                break;
        }
    }

    public boolean createPath(Follower follower, Pose previousPose) {
        if (type != StageType.DRIVE) return false;
        targetPath = follower.pathBuilder()
                .addPath(new BezierLine(previousPose, targetPose))
                .setConstantHeadingInterpolation(targetPose.getHeading())
                .build();
        return true;
    }

    public void startRunning(Follower follower) {
        state = StageState.RUNNING;
        timer.reset();

        switch (type) {
            case DRIVE:
                follower.followPath(targetPath);
                break;
            case SHOOT:
                RobotController.changeLeftAcceleration(RobotController.SHOOTER_POWER_L);
                RobotController.changeRightAcceleration(RobotController.SHOOTER_POWER_R);
            default:
                break;
        }
    }

    private int innerState = 0;

    public boolean runLoop(Follower follower) {
        if (state != StageState.RUNNING) return false;

        switch (type) {
            case DRIVE:
                if (!follower.isBusy()) {
                    state = StageState.DONE;
                    return false;
                }
                break;
            case WAIT:
                if (timer.seconds() >= waitTime) {
                    state = StageState.DONE;
                    return false;
                }
                break;
            case SHOOT:
                if (innerState == 0 && timer.seconds() >= 2) {
                    RobotController.changeTransInRunningMode(1);
                    innerState = 1;
                }
                if (innerState == 1 && timer.seconds() >= 3) {
                    RobotController.openShooter();
                    innerState = 2;
                }
                if (innerState == 2 && timer.seconds() >= 8) {
                    RobotController.closeShooter();
                    RobotController.changeTransInRunningMode(1);
                    RobotController.changeLeftAcceleration(-200);
                    RobotController.changeRightAcceleration(-200);
                    innerState = 3;
                    state = StageState.DONE;
                    return false;
                }
                break;
            default:
                break;
        }

        return true;
    }
}

@Autonomous(name = "BiobuzzAuto", preselectTeleOp = "BiobuzzTeleOp")
public class BiobuzzAuto extends OpMode {
    private Follower follower;

    DriverHubCLIMenu[] initMenus = {
            new DriverHubCLIMenu.Builder().caption("Start position").choices("S-A", "S-B").build()
    };

    ArrayList<AutoStage> autoStages = new ArrayList<AutoStage>();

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

    private final Pose[] startPositions = {
            new Pose(0, 0, Math.toRadians(0)),
            new Pose(0, 51.5, Math.toRadians(0))
    };
    private Pose prevPose = new Pose(0, 0, Math.toRadians(0));

    @Override
    public void init() {
        // Create Pedro follower
        follower = Constants.createFollower(hardwareMap);

        // Tell Pedro where the robot physically starts
        follower.setStartingPose(prevPose);

        RobotController.init(hardwareMap);
    }

    private enum INIT_STATE {
        INITIAL,
        STAGE_LIST,
        CREATE_STAGE
    }

    private INIT_STATE initState = INIT_STATE.INITIAL;
    private int selectedStage = -1;

    private void changeSelectedStage(int step) {
        selectedStage = (selectedStage + 1 + step + autoStages.size() + 1) % (autoStages.size() + 1) - 1;
    }

    private int currentInitMenu = 0;

    @Override
    public void init_loop() {
        switch (initState) {
            case INITIAL:
                if (currentInitMenu >= initMenus.length) {
                    initState = INIT_STATE.STAGE_LIST;
                    break;
                }
                DriverHubCLIMenu initMenu = initMenus[currentInitMenu];

                populateTelemetry(initMenu.getTelemetry());
                telemetry.update();

                if (gamepad1.dpadUpWasPressed()) {
                    initMenu.selectPrevious();
                } else if (gamepad1.dpadDownWasPressed()) {
                    initMenu.selectNext();
                } else if (gamepad1.crossWasPressed()) {
                    initMenu.confirm();
                    currentInitMenu++;
                }
                break;
            case STAGE_LIST:
                for (int i = -1; i < autoStages.size(); i++) {
                    String name = (i == -1 ? "START" : autoStages.get(i).getName());

                    String line = (i == selectedStage ? String.format("--> %s", name) : name);

                    telemetry.addLine(line);
                }

                telemetry.update();

                if (gamepad1.dpadDownWasPressed()) {
                    changeSelectedStage(+1);
                } else if (gamepad1.dpadUpWasPressed()) {
                    changeSelectedStage(-1);
                } else if (gamepad1.squareWasPressed()) {
                    if (selectedStage != -1) {
                        autoStages.remove(selectedStage);
                        changeSelectedStage(0);
                    }
                } else if (gamepad1.crossWasPressed()) {
                    autoStages.add(selectedStage + 1, new AutoStage());
                    changeSelectedStage(1);
                    initState = INIT_STATE.CREATE_STAGE;
                }
                break;
            case CREATE_STAGE:
                populateTelemetry(autoStages.get(selectedStage).getTelemetry());
                telemetry.update();

                if (gamepad1.dpadDownWasPressed()) {
                    autoStages.get(selectedStage).selectNext();
                } else if (gamepad1.dpadUpWasPressed()) {
                    autoStages.get(selectedStage).selectPrevious();
                } else if (gamepad1.crossWasPressed()) {
                    autoStages.get(selectedStage).confirm();
                } else if (gamepad1.circleWasPressed()) {
                    autoStages.remove(selectedStage);
                    changeSelectedStage(-1);
                    initState = INIT_STATE.STAGE_LIST;
                    break;
                }

                if (autoStages.get(selectedStage).created()) {
                    initState = INIT_STATE.STAGE_LIST;
                }

                break;
            default:
                break;
        }
    }

    @Override
    public void start() {
        prevPose = startPositions[initMenus[0].confirmed];
        follower.setPose(prevPose);
        for (int i = 0; i < autoStages.size(); i++) {
            if (autoStages.get(i).createPath(follower, prevPose)) {
                prevPose = autoStages.get(i).targetPose;
            }
        }
        selectedStage = 0;
        if (!autoStages.isEmpty()) autoStages.get(0).startRunning(follower);
    }

    @Override
    public void loop() {
        // This MUST be called continuously
        follower.update();

        telemetry.addData("X", follower.getPose().getX());
        telemetry.addData("Y", follower.getPose().getY());
        telemetry.addData("Heading", Math.toDegrees(follower.getPose().getHeading()));
        telemetry.addData("Busy", follower.isBusy());
        telemetry.addData("State", (selectedStage < autoStages.size() ? autoStages.get(selectedStage).getName() : "DONE"));

        if (selectedStage >= autoStages.size()) {
            return;
        }

        telemetry.addData("State timer", String.format("%.2f s", autoStages.get(selectedStage).getSeconds()));
        telemetry.update();

        if (!autoStages.get(selectedStage).runLoop(follower)) {
            selectedStage++;
            if (selectedStage < autoStages.size()) {
                autoStages.get(selectedStage).startRunning(follower);
            }
            return;
        }
    }

    @Override
    public void stop() {
        RobotController.autonomousEndPose = follower.getPose();
    }
}
