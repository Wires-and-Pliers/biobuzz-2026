package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.groups.Groups.sequential;
import com.qualcomm.robotcore.hardware.DcMotor;

/*
67
aura
skibidi ohio
rizz 2011 Jupiter incident
hey its me
its verity
Rush E


 */
@Autonomous
public class PedroMovement extends OpMode {

    private DcMotor flywheel;
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    int counter = 0;

    double LAUNCH_POWER = 0.3;
    String team = "red";
    Pose[] Positions = {p.of(0,0,0), p.of(0,70.75,0),
            p.of(0,141.5,0)};
    Pose[] MirroredPositions = {p.of(141.5, 0, 180), p.of(141.5,70.75, 180),
                                p.of(141.5, 141.5, 180)};

    // Poses
    private Pose startPose = p.of(48, 0, 270);
    private final Pose park = p.of(5, 5, 90);

    private final Pose end = p.of(48, 14, 270);
    private final Pose point1Control1 = p.of(-10, 20, 0);
    public Path curveTest() {
        return curve(startPose, point1Control1, end).linear(startPose, end);
    }


    private Command autoRoutine() {
        return sequential(
                follow(follower, curveTest())
        );
    }


    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        flywheel = hardwareMap.get(DcMotor.class, "flywheel");

    }
    @Override
    public void init_loop() {

        if (gamepad1.dpadDownWasPressed() && team == "blue"){
            counter++;
            startPose = Positions[counter];
            if (counter > 2){
                counter = 0;
            }
        }
        if (gamepad1.dpadDownWasPressed()  && team == "blue"){
            counter++;
            if (counter > 2){
                counter = 0;
            }

            startPose = MirroredPositions[counter];
        }
        if (gamepad1.dpadRightWasPressed()&&team == "red") {
            team = "blue";
        }
        else if (gamepad1.dpadLeftWasPressed()&&team == "blue") {
            team = "red";
        }
        telemetry.addData("team: ", team);
        telemetry.addData("x: ", startPose.x());
        telemetry.addData("y: ", startPose.y());
        telemetry.addData("heading: ", startPose.heading());
        telemetry.update();

    }
//
    @Override
    public void start() {

        schedule(autoRoutine());
        launch();
    }

    @Override
    public void loop() {

        follower.update();
        Scheduler.execute();

    }

    public void launch() {
        /* Loop later idk and idc
       while (double flywheel.power < LAUNCH_POWER; int i=0; i++ ){
           flywheel.setPower(0.3);
        }
        */
        flywheel.setPower(LAUNCH_POWER);

    }
}
