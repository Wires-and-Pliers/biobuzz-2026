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
import com.qualcomm.robotcore.hardware.Servo;
import static com.pedropathing.ivy.commands.Commands.*;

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

    private DcMotor intake;
    private Follower follower;



    private Servo bob;
    private PoseFactory p = PoseFactory.degrees();
    int startPoseIndex = 0;
    String[] startPoseNames = {"audience corner","center of wall","dark corner"};

    int pathIndex = 0;
    String[] pathNames = {"launch flower launch"}; // todo add these options when we add other options
    //todo also make better names
    double bobOpen = 0;
    double bobClose = 0.5;
    double LAUNCH_POWER = 0.3;
    double INTAKE_POWER = 1.0;
    int INTAKE_TIME = 3000;
    String team = "red";
    /*Pose[] RedPositions = {p.of(0,0,0), p.of(0,70.75,0),
            p.of(0,141.5,0)};
    Pose[] BluePositions = {p.of(141.5, 0, 180), p.of(141.5,70.75, 180),
                                p.of(141.5, 141.5, 180)};
*/

    // Poses
    private Pose startPose;
    private Pose park;


    private Pose pollenIntake; //position of pollen in the corner

    private Pose launch;

    //private final Pose point1Control1 = p.of(-, 20, 0);
    private final Pose center = p.of(70.75,70.75,0);
    public Path pathStartCornerToLaunch() {
        return line(startPose, launch).linear(startPose, launch);
    }

    public Path pathLaunchtoIntake() {
        return line(launch, pollenIntake).linear(launch, pollenIntake);
    }

    public Path pathIntaketoLaunch() {
        return line(pollenIntake, launch).linear(pollenIntake, launch);
    }

    public Path pathGenerator(Pose start, Pose end){
        return line(start, end).linear(start, end);
    }
    private Command autonomousRoutine() {
        return sequential(
                follow(follower, pathGenerator(startPose, launch)),
                launch(),
                follow(follower, pathGenerator(launch, pollenIntake)),
                intake(),
                follow(follower, pathGenerator(pollenIntake, launch))
        );
        //return goToLaunch
        //return goToFlower
        //return backToLaunch

    }



    @Override
    public void init() {
        Scheduler.reset();
        createPoses();

        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        flywheel = hardwareMap.get(DcMotor.class, "flywheel");
        intake = hardwareMap.get(DcMotor.class, "intake");
        bob = hardwareMap.get(Servo.class, "bob");

    }
//
    @Override
    public void init_loop() {

        if (gamepad1.dpadUpWasPressed()) {
            startPoseIndex++;
            if (startPoseIndex > 2) {
                startPoseIndex = 0;
            }
        }
        if (gamepad1.dpadRightWasPressed() && team == "red") {
            team = "blue";
        } else if (gamepad1.dpadLeftWasPressed() && team == "blue") {
            team = "red";
        }


        telemetry.addData("team: ", team);
        telemetry.addData("x: ", startPose.x());
        telemetry.addData("y: ", startPose.y());
        telemetry.addData("heading: ", startPose.heading());
        telemetry.addData("Starting Position: ", startPoseIndex);
        telemetry.addData("Starting Position Name: ", startPoseNames[startPoseIndex]);
        telemetry.update();

    }

    //
    @Override
    public void start() {

        if (team.equals("blue")) {
            p = p.mirrorAroundPoint(center);
        }

        Scheduler.schedule(autonomousRoutine());
        //launch(); //see if this should be removed - TJ



    }

    private void createPoses() {
        Pose[] StartPositions = {p.of(0, 0, 0), p.of(0, 70.75, 0),
                p.of(0, 141.5, 0)};
        startPose = StartPositions[startPoseIndex];
        park = p.of(5, 5, 90);
        launch = p.of(48, 14, 270);
        pollenIntake = p.of(0, 0, 270);

        telemetry.addData("start heading: ", startPose.heading());
        telemetry.addData("end heading: ", pollenIntake.heading());
        telemetry.update();

    }

    @Override
    public void loop() {

        follower.update();
        Scheduler.execute();

    }

    public Command launch() {
        double bobPrecision = 0.1;
        Command turnOnFlywheel = Command.build()
                // .setStart, .setExecute, and .setDone are all optional parts to each command
                .setExecute(() -> flywheel.setPower(LAUNCH_POWER))

                .setDone(() -> Math.abs(flywheel.getPower() - LAUNCH_POWER) < LAUNCH_POWER * 0.1);
        Command openBob = Command.build()
                .setExecute(() -> bob.setPosition(bobOpen))
                .setDone(() -> Math.abs(bob.getPosition() - bobOpen) < bobPrecision);
        Command turnOnIntake = Command.build()
                .setExecute(() -> intake.setPower(INTAKE_POWER))
                .setDone(() -> Math.abs(intake.getPower() - INTAKE_POWER) < INTAKE_POWER * 0.1);
        Command closeBob = Command.build()
                .setExecute(() -> bob.setPosition(bobClose))
                .setDone(() -> Math.abs(bob.getPosition() - bobClose) < bobPrecision);
         Command stopIntake = Command.build()
                 .setExecute(() -> intake.setPower(0));

        return sequential(turnOnFlywheel, openBob, turnOnIntake, waitMs(INTAKE_TIME), closeBob, stopIntake);
    }
//random comment
    public Command intake() {
        Command turnOnIntake = Command.build()
                .setExecute(() -> intake.setPower(INTAKE_POWER))
                .setDone(() -> Math.abs(intake.getPower() - INTAKE_POWER) < INTAKE_POWER * 0.1);
        Command stopIntake = Command.build()
                .setExecute(() -> intake.setPower(0));
        return sequential(turnOnIntake, waitMs(INTAKE_TIME), stopIntake);
    }
}
//        We're no strangers to love
//        You know the rules and so do I
//        A full commitment's what I'm thinking of
//        You wouldn't get this from any other guy
//        I just wanna tell you how I'm feeling
//        Gotta make you understand
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you
//        We've known each other for so long
//        Your heart's been aching, but you're too shy to say it
//        Inside, we both know what's been going on
//        We know the game, and we're gonna play it
//        And if you ask me how I'm feeling
//        Don't tell me you're too blind to see
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you
//        Ooh (Give you up)
//        Ooh-ooh (Give you up)
//        Ooh (Never gonna give, never gonna give)
//        Give you up
//        Ooh-ooh (Never gonna give, never gonna give)
//        Give you up
//        We've known each other for so long
//        Your heart's been aching, but you're too shy to say it
//        Inside, we both know what's been going on
//        We know the game, and we're gonna play it
//        I just wanna tell you how I'm feeling
//        Gotta make you understand
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you
//        Never gonna give you up
//        Never gonna let you down
//        Never gonna run around and desert you
//        Never gonna make you cry
//        Never gonna say goodbye
//        Never gonna tell a lie and hurt you