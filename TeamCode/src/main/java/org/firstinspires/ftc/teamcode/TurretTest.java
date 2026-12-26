package org.firstinspires.ftc.teamcode;
/*
Copyright (c) 2024 Limelight Vision

All rights reserved.

Redistribution and use in source and binary forms, with or without modification,
are permitted (subject to the limitations in the disclaimer below) provided that
the following conditions are met:

Redistributions of source code must retain the above copyright notice, this list
of conditions and the following disclaimer.

Redistributions in binary form must reproduce the above copyright notice, this
list of conditions and the following disclaimer in the documentation and/or
other materials provided with the distribution.

Neither the name of FIRST nor the names of its contributors may be used to
endorse or promote products derived from this software without specific prior
written permission.

NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR
TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF
THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/

import static java.lang.Math.sin;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * This OpMode illustrates how to use the Limelight3A Vision Sensor.
 *
 * @see <a href="https://limelightvision.io/">Limelight</a>
 *
 * Notes on configuration:
 *
 *   The device presents itself, when plugged into a USB port on a Control Hub as an ethernet
 *   interface.  A DHCP server running on the Limelight automatically assigns the Control Hub an
 *   ip address for the new ethernet interface.
 *
 *   Since the Limelight is plugged into a USB port, it will be listed on the top level configuration
 *   activity along with the Control Hub Portal and other USB devices such as webcams.  Typically
 *   serial numbers are displayed below the device's names.  In the case of the Limelight device, the
 *   Control Hub's assigned ip address for that ethernet interface is used as the "serial number".
 *
 *   Tapping the Limelight's name, transitions to a new screen where the user can rename the Limelight
 *   and specify the Limelight's ip address.  Users should take care not to confuse the ip address of
 *   the Limelight itself, which can be configured through the Limelight settings page via a web browser,
 *   and the ip address the Limelight device assigned the Control Hub and which is displayed in small text
 *   below the name of the Limelight on the top level configuration screen.
 */
@TeleOp(name = "Sensor: TurretTest", group = "Sensor")
public class TurretTest extends LinearOpMode {

    private Limelight3A limelight;
    private CRServo turret;
    double xOffset;
    double yOffset;
    double power = 0;
    double max = 0.1;
    double min = -0.1;
    double powerT = 0;
    double bandwidth = 0.3;
    double farOffset = 9.0;
    double nearOffset = 41;
    int[] blueGoal1 = {39, 40, 38, 41};
    Map<Integer, Double> offsetMap = new HashMap<>();
    private LLResultTypes.FiducialResult pickGoalTag(List<LLResultTypes.FiducialResult> fiducialResults){
        for (int wantedID : blueGoal1) {
            for(LLResultTypes.FiducialResult fr : fiducialResults){
                if (fr.getFiducialId() == wantedID) {
                    return fr;
                }
            }
        }
        return null;
    }


    @Override
    public void runOpMode() throws InterruptedException
    {
        DecimalFormat df = new DecimalFormat("#.##");
        df.setRoundingMode(RoundingMode.FLOOR);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        turret = hardwareMap.get(CRServo.class, "turret");

        offsetMap.put(38, farOffset);
        offsetMap.put(39, nearOffset);
        offsetMap.put(40, -nearOffset);
        offsetMap.put(41, -farOffset);

        telemetry.setMsTransmissionInterval(11);

        limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.  If you neglect to call start(), getLatestResult() will return null.
         */
        limelight.start();

        telemetry.addData(">", "Robot Ready.  Press Play.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {

            telemetry.addData("servo power", powerT);
            LLStatus status = limelight.getStatus();

            LLResult result = limelight.getLatestResult();
            if (result.isValid()) {
                // Access general information
                Pose3D botpose = result.getBotpose();

                telemetry.addData("tx", df.format(result.getTx()));
                // Get the x angle from the Camera Data


                telemetry.addData("Botpose", botpose.toString());

                List<LLResultTypes.FiducialResult> fiducialResults = result.getFiducialResults();

                LLResultTypes.FiducialResult tag = pickGoalTag(fiducialResults);
                if (tag !=null){
                    int tagId = tag.getFiducialId();
                    double angleX = tag.getTargetXDegrees() + offsetMap.getOrDefault(tagId, 0.0);
                    telemetry.addData("target tag", tag.getFiducialId());
                    telemetry.addData("angle offset X", angleX);
                    if (Math.abs(angleX)>=bandwidth) {
                        powerT = Math.max(min, Math.min(max, angleX));
                    } else {
                        powerT=0;
                    }
                } else {
                    telemetry.addData("target tag:", "none");
                    powerT = 0;
                }
                if (gamepad1.aWasPressed()){
                    bandwidth += 0.1;
                }
                if (gamepad1.bWasPressed()){
                    bandwidth -= 0.1;
                }
                telemetry.addData("bandwidth:", bandwidth);

                // Calculate distance to AprilTag
                /* Some experimental results
                 * Measured | Real
                 * 153      | 158
                 * 141      | 147
                 * 207      | 200
                 * 135      | 134 */
                double heightLimelight = 11.0;
                double AprilTagHeight = 126.0;
                // double distanceToTag = (AprilTagHeight-heightLimelight)/sin((45.0+angleY) * Math.PI /180.0);
                // telemetry.addData("Distance To Tag: ", df.format(distanceToTag));
            } else {
                telemetry.addData("Limelight", "No data available");
                powerT = 0;

            }
            telemetry.update();
            turret.setPower(powerT);
        }
        limelight.stop();
    }
}