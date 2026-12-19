package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad2;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;


    public class Handoff  {

        private IMU imu;
        private DcMotor IntakeOuttake; // linearSlideMotor0


        public void init() {
            // DC motors
            IntakeOuttake = hardwareMap.get(DcMotor.class, "Handoff");
            IntakeOuttake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            IntakeOuttake.setDirection(DcMotorSimple.Direction.REVERSE);

            // IMU setup
            imu = hardwareMap.get(IMU.class, "imu");
            RevHubOrientationOnRobot RevOrientation = new RevHubOrientationOnRobot(
                    RevHubOrientationOnRobot.LogoFacingDirection.UP,
                    RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
            imu.initialize(new IMU.Parameters(RevOrientation));
        }


        public void loop() {
            // Check if the B button on gamepad 2 is pressed
            if (gamepad2.y) {
                IntakeOuttake.setPower(1.0); // Full speed intake
            }
            // Stop the motor when the button is not pressed
            else {
                IntakeOuttake.setPower(0.0);
            }
        }
    }






