package org.firstinspires.ftc.teamcode.teleop;

import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name="Pedro TeleOp")
public class pedroTeleop extends OpMode {
    private Follower follower;
    Telemetry panelsTelemetry;
    private FieldManager panelsField;

    // Init hardware
    DcMotor intake;
    DcMotor fly;
    Servo bob;
    Servo pollenCatcher;

    // servo location constants
    double bobOpen = 0;
    double bobClose = 0.5;
    double pollenCatcherUp = 0.95;
    double pollenCatcherDown = 0.37;
    boolean catcherUp = true;
    boolean flywheelOn = false;
    double flywheelPower = -0.72;
    double intakePower = 1.0;

    // Which constant the dpad is adjusting
    String[] names = {"bobOpen", "bobClose", "pollenCatcherUp", "pollenCatcherDown", "flywheelPower", "intakePower"};
    int adjusting = 4;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        panelsTelemetry = PanelsTelemetry.INSTANCE.getFtcTelemetry();
        panelsField = PanelsField.INSTANCE.getField();

        // Hardware maps of hardware
        fly = hardwareMap.get(DcMotor.class, "flywheel");
        intake = hardwareMap.get(DcMotor.class, "intake");
        bob = hardwareMap.get(Servo.class, "bob");
        pollenCatcher = hardwareMap.get(Servo.class, "pollen_catcher");

        // Start at init positions for bob and pollen catcher
        pollenCatcher.setPosition(pollenCatcherUp);
        bob.setPosition(bobClose);
    }
    @Override
    public void loop() {
        // Assign variables to the various inputs
        double forward = -gamepad1.left_stick_y;
        double lateral = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;

        DrivePowers powers = ManualDrive.fieldCentric(
                forward,
                lateral,
                turn,
                follower.pose().heading()
        );

        // Pedro pathing driving with the follower
        ManualDrive.driveOrHold(follower, powers);
        follower.update();
        Pose robotPose = follower.pose(); // Gets pose of follower

        // Intake code: right trigger
        if (gamepad1.right_trigger > 0.1){
            intake.setPower(intakePower);
        } else if (gamepad1.right_bumper){
            intake.setPower(-intakePower);
        } else {
            intake.setPower(0);
        }

        // flywheel code: do left trigger
        if (gamepad1.left_trigger_pressed){
            if (!flywheelOn) {
                fly.setPower(flywheelPower);
                flywheelOn = true;
            } else {
                fly.setPower(0);
                flywheelOn = false;
            }
        }
        telemetry.addData("flywheel ", flywheelOn);

        // Bob (flywheel gate): a
        if (gamepad1.a){
            bob.setPosition(bobClose);
        } else {
            bob.setPosition(bobOpen);
        }

        // Pollen catcher: b
        if (gamepad1.bWasPressed()){
            if (catcherUp){
                pollenCatcher.setPosition(pollenCatcherDown);
                catcherUp = false;
            }
            else {
                pollenCatcher.setPosition(pollenCatcherUp);
                catcherUp = true;
            }
        }

        // Select a constant with dpad left and right
        if (gamepad1.dpadLeftWasPressed()){
            adjusting = (adjusting + names.length - 1) % names.length;
        }
        if (gamepad1.dpadRightWasPressed()){
            adjusting = (adjusting + 1) % names.length;
        }

        // Adjust it with dpad up and down
        double change = 0;
        if (gamepad1.dpadUpWasPressed()){
            change = 0.01;
        } else if (gamepad1.dpadDownWasPressed()){
            change = -0.01;
        }

        double value = 0; // Just for telemetry
        switch (adjusting){ // a lot of if statements condensed
            case 0: bobOpen += change; value = bobOpen; break;
            case 1: bobClose += change; value = bobClose; break;
            case 2: pollenCatcherUp += change; value = pollenCatcherUp; break;
            case 3: pollenCatcherDown += change; value = pollenCatcherDown; break;
            // These need to be upper and lower bound
            case 4: flywheelPower = updateVariable(flywheelPower, change, -1, 1); value = flywheelPower; break;
            case 5: intakePower = updateVariable(intakePower, change, -1, 1); value = intakePower; break;
        }
        telemetry.addData("adjusting " + names[adjusting], "%.2f", value); // Don't forget telemetry

        // Apply changes right away (bob and intake already update every loop)
        pollenCatcher.setPosition(catcherUp ? pollenCatcherUp : pollenCatcherDown); // Ternary operator (condensed if)
        // If catcherUp, set it to pollenCatcherUp, else, pollenCatcherDown
        fly.setPower(flywheelOn ? flywheelPower : 0);

        // Panels Telemetry: should also output to driver station
        panelsTelemetry.addData("Robot X", robotPose.x());
        panelsTelemetry.addData("Robot Y", robotPose.y());
        panelsTelemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
        panelsTelemetry.update();

        // Telemetry
        telemetry.addData("Robot X", robotPose.x());
        telemetry.addData("Robot Y", robotPose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
        telemetry.update();

        updateField(robotPose.x(), robotPose.y(), robotPose.heading());
    }

    private double updateVariable(double input, double increment, double min, double max){
        input += increment;
        // Upper and lower bound the input to min and max
        if (input > max){input = max;}
        if (input < min){input = min;}
        return input;
    }

    public void updateField(double x, double y, double heading) {
        panelsField.moveCursor(x, y);
        panelsField.circle(1.5); // Draw a circle with radius 1.5
        panelsField.moveCursor(x + (Math.cos(Math.toRadians(heading)) * 3), y + (Math.sin(Math.toRadians(heading)) * 3));
        panelsField.line(x, y); // Draw line to indicate heading
        panelsField.update();
    }
}