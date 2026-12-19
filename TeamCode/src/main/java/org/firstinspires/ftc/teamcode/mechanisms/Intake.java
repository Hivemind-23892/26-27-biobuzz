package org.firstinspires.ftc.teamcode.mechanisms;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad2;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;

public class Intake extends OpMode{
    private IMU imu;
    private DcMotor intake;


    public void init() {
        // Initialize intake motor (must match the exact name in your Driver Station Robot Configuration)
        intake = hardwareMap.get(DcMotor.class, "Intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // IMU setup
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot revOrientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
        imu.initialize(new IMU.Parameters(revOrientation));

        telemetry.addData("Status", "Initialized");
    }

    public void loop() {
        // Check if right trigger is pressed (value goes from 0.0 to 1.0)
        if (gamepad2.right_trigger > 0.1) {
            intake.setPower(1.0); // Full speed intake
        }
        // Check if left trigger is pressed
        else if (gamepad2.left_trigger > 0.1) {
            intake.setPower(-1.0); // Full speed outtake/reverse
        }
        // Stop the motor when neither is pressed
        else {
            intake.setPower(0.0);
        }

        telemetry.addData("Intake Power", intake.getPower());
        telemetry.update();
    }
    public void run(){
        intake.setPower(1.0);
    }
public void stop(){
        intake.setPower(0);
}

}