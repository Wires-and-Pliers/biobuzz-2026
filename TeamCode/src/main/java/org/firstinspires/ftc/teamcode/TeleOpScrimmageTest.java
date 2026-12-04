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

    DcMotor frontLeftDrive = null;
    DcMotor backLeftDrive = null;
    DcMotor frontRightDrive = null;
    DcMotor backRightDrive = null;
    IMU imu;
    DcMotor intake;
    DcMotor fly;
    Servo bob;
    Servo pollenCatcher;
    double bobOpen = 0;
    double bobClose = 0.5;
    double pollenCatcherUp = 0;
    double pollenCatcherDown = 0.5;


    Movement Move = null;

    @Override

    public void init(){
        Move = new Movement(hardwareMap, telemetry);
        fly = hardwareMap.get(DcMotor.class, "flywheel");
        intake = hardwareMap.get(DcMotor.class, "intake");
        bob = hardwareMap.get(Servo.class, "bob");
        pollenCatcher = hardwareMap.get(Servo.class, "pollen_catcher");

        pollenCatcher.setPosition(pollenCatcherUp);
        bob.setPosition(bobClose);
    }


    public void loop(){

        Move.driveFieldRelative(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        if (gamepad1.right_trigger > 0.1){
            intake.setPower(1);
        } else if (gamepad1.right_bumper){
            intake.setPower(-1);
        } else {
            intake.setPower(0);
        }

        if (gamepad1.left_trigger > 0.1){
            fly.setPower(1);
            telemetry.addData("flywheel:", "test");
            telemetry.update();
        } else if (gamepad1.left_bumper){
            fly.setPower(-1);
        } else {
            fly.setPower(0);
        }

        if (gamepad1.aWasPressed()){
            bob.setPosition(bobOpen);
        } else if (gamepad1.bWasPressed()){
            bob.setPosition(bobClose);
        }

        if (gamepad1.xWasPressed()){
            pollenCatcher.setPosition(pollenCatcherDown);
        } else if (gamepad1.yWasPressed()){
            pollenCatcher.setPosition(pollenCatcherUp);
        }
    }
}
