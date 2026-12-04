package org.firstinspires.ftc.teamcode;


import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcontroller.external.samples.externalhardware.RobotHardware;

@TeleOp(name="Scrimmage TeleOp")


public class TeleOpScrimmageTest extends OpMode {

    // Hardware inits
    DcMotor frontLeftDrive = null;
    DcMotor backLeftDrive = null;
    DcMotor frontRightDrive = null;
    DcMotor backRightDrive = null;
    IMU imu;
    DcMotor intake;
    DcMotor fly;
    Servo bob;
    Servo pollenCatcher;

    // servo location constants
    double bobOpen = 0;
    double bobClose = 0.5;
    double pollenCatcherUp = 0;
    double pollenCatcherDown = 0.5;
    boolean catcherUp = true;
    boolean flywheel = false;


    Movement Move = null;

    @Override

    public void init(){
        // init class Movement
        Move = new Movement(hardwareMap, telemetry);

        // Hardware maps of hardware
        fly = hardwareMap.get(DcMotor.class, "flywheel");
        intake = hardwareMap.get(DcMotor.class, "intake");
        bob = hardwareMap.get(Servo.class, "bob");
        pollenCatcher = hardwareMap.get(Servo.class, "pollen_catcher");

        // Start at init positions for bob and pollen catcher
        pollenCatcher.setPosition(pollenCatcherUp);
        bob.setPosition(bobClose);
    }


    public void loop(){
        // Drive code
        Move.driveFieldRelative(gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);

        // Intake code: right trigger
        if (gamepad1.right_trigger > 0.1){
            intake.setPower(1);
        } else if (gamepad1.right_bumper){
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }

        // flywheel code: do left trigger
        if (gamepad1.left_trigger_pressed){
            if (!flywheel) {
                fly.setPower(-0.7);
                flywheel = true;
                telemetry.addData("flywheel:", "test");
                telemetry.update();
            }
         else {
            fly.setPower(0);
            flywheel = false;
         }
        }

        // Bob (flywheel gate): a
        if (gamepad1.a){
            bob.setPosition(bobClose);
        } else {
            bob.setPosition(bobOpen);
        }

        // Pollen catcher: x
        if (gamepad1.bWasPressed()){
            if (catcherUp){
            pollenCatcher.setPosition(pollenCatcherDown);
            catcherUp = false;
            }
            else {
                pollenCatcher.setPosition(pollenCatcherDown);
                catcherUp = true;
            }
        }
    }
}
