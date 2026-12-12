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

import java.util.Objects;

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
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    int counter = 0;
    String team = "red";
    Pose[] Positions = {p.of(0,0,0), p.of(0,70.75,0),
            p.of(0,141.5,0)};
    Pose[] MirroredPositions = {p.of(141.5, 0, 180), p.of(141.5,70.75, 180),
                                p.of(141.5, 141.5, 180)};

    // Poses
    private Pose startPose = p.of(0, 0, 0);
    private final Pose end = p.of(10, 40, 90);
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

    }
    @Override
    public void init_loop() {

        // Dpad down changes starting position
        if (gamepad1.dpadDownWasPressed() && Objects.equals(team, "red")){
            counter++;
            startPose = Positions[counter];
            if (counter > 2){
                counter = 0;
            }
        }
        if (gamepad1.dpadDownWasPressed()  && Objects.equals(team, "blue")){
            counter++;
            if (counter > 2){
                counter = 0;
            }
            startPose = MirroredPositions[counter];
        }

        // Dpad left and right change team
        if (gamepad1.dpadRightWasPressed() && Objects.equals(team, "red")) {
            team = "blue";
        }
        if (gamepad1.dpadLeftWasPressed() && Objects.equals(team, "blue")) {
            team = "red";
        }

        // Telemetry
        telemetry.addData("team: ", team);
        telemetry.addData("x: ", startPose.x());
        telemetry.addData("y: ", startPose.y());
        telemetry.addData("heading: ", startPose.heading());
        telemetry.update();
    }

    @Override
    public void start() {
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
    }


    // TODO depends on hardware
    private void launch(){
        ;
    }
}