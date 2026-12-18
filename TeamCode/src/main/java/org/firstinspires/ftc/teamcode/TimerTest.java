package org.firstinspires.ftc.teamcode;


import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import java.util.Timer;
import java.util.TimerTask;

import org.firstinspires.ftc.robotcontroller.external.samples.externalhardware.RobotHardware;

@TeleOp(name="Timer Test")



public class TimerTest extends OpMode {


    boolean timer = false;
    long startTime = 0;
    long endTime = 0;
    double time = 0;
    double intake = 0;


    @Override
    public void init() {

    }



    @Override
    public void loop() {

        long timeTotal = System.currentTimeMillis();

        if (gamepad1.b) {
            if (!timer){
                startTime = System.currentTimeMillis();
                timer = true;
            }
            if (timer){
                long endTime = System.currentTimeMillis();
                double time = endTime - startTime;
                intake =  1 - (time/1000);
                telemetry.addData("time:", time);
                telemetry.addData("start time:", startTime);
                telemetry.addData("end time:", endTime);
                telemetry.addData("intake power:", intake);
            }
        } else {
            timer = false;
            intake = 1;
            time = 0;
            telemetry.addData("time:", time);
            telemetry.addData("start time:", startTime);
            telemetry.addData("end time:", endTime);
            telemetry.addData("intake power:", intake);
        }

        telemetry.addData("total time", timeTotal);
        telemetry.update();


    }
}