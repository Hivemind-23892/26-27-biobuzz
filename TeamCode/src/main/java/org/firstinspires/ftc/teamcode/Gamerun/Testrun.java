package org.firstinspires.ftc.teamcode.Gamerun;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.TouchSensor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.MecanumDrive;

import java.util.List;

@TeleOp(name = "Game", group = "TeleOp")
public class Testrun extends OpMode {

//    private IMU imu;

    // Drivetrain
//    MecanumDrive drive = new MecanumDrive();
//    double forward, strafe, rotate;

    private DcMotor topleft;
    private DcMotor topright;
    private DcMotor bottomleft;
    private DcMotor bottomright;

    // Mechanism hardware
    private TouchSensor touchSensor;
    private DcMotor outtake;
    private DcMotor intakeOuttake; // Handoff motor
    private DcMotor intake;

    @Override
    public void init() {
//        List<IMU> imus = hardwareMap.getAll(IMU.class);
//        if (!imus.isEmpty()) {
//            imu = hardwareMap.get(IMU.class, "imu");
//            IMU.Parameters parameters = new IMU.Parameters(
//                    new RevHubOrientationOnRobot(
//                            RevHubOrientationOnRobot.LogoFacingDirection.UP,
//                            RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
//                    ));
//            imu.initialize(parameters);
//        } else {
//            telemetry.addData("IMU Error", "No IMU found in active robot configuration");
//        }
        // COMMENTED OUT: This line inside MecanumDrive looks for "imu" and causes the crash
//         drive.init(hardwareMap);

        // --- 1. DRIVETRAIN INITIALIZATION ---
        topleft = hardwareMap.get(DcMotor.class, "topleft");
        topleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        topright = hardwareMap.get(DcMotor.class, "topright");
        topright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        bottomleft = hardwareMap.get(DcMotor.class, "bottomleft");
        bottomleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        bottomright = hardwareMap.get(DcMotor.class, "bottomright");
        bottomright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Standard left side reversal
        topleft.setDirection(DcMotorSimple.Direction.REVERSE);
        bottomleft.setDirection(DcMotorSimple.Direction.REVERSE);

        // --- 2. MECHANISM INITIALIZATION ---
        touchSensor = hardwareMap.get(TouchSensor.class, "touchsensor");
        outtake = hardwareMap.get(DcMotor.class, "outtake");
        intakeOuttake = hardwareMap.get(DcMotor.class, "handoff");
        intake = hardwareMap.get(DcMotor.class, "intake");

        // Set mechanism motor directions
        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeOuttake.setDirection(DcMotorSimple.Direction.REVERSE);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        // Reset encoders and set mechanism motors to velocity/power control
        outtake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakeOuttake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intakeOuttake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    @Override
    public void loop() {
        // --- 1. INDIVIDUAL BUTTON & SENSOR CONTROLS ---
        boolean isPressed = touchSensor.isPressed();
        telemetry.addData("Touch Sensor", isPressed ? "Pressed!" : "Not Pressed");

        // INTAKE -> Gamepad1 'A' (or Touch Sensor)
        if (gamepad2.a || isPressed) {
            intake.setPower(0.8);
        } else {
            intake.setPower(0);
        }

        // HANDOFF -> Gamepad1 'B' (or Touch Sensor)
        if (gamepad2.b || isPressed) {
            intakeOuttake.setPower(-1);
        } else {
            intakeOuttake.setPower(0);
        }

        // OUTTAKE -> Gamepad1 'Y' (or Touch Sensor)
        if (gamepad2.y || isPressed) {
            outtake.setPower(0.5);
        } else {
            outtake.setPower(0);
        }

        telemetry.addData("Outtake Ticks", outtake.getCurrentPosition());
        telemetry.update();


        double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
        double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
        double rx = gamepad1.right_stick_x;



//        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

//        double rotX = x * Math.cos(-botHeading) - y * Math.sin(-botHeading);
//        double rotY = x * Math.sin(-botHeading) + y * Math.cos(-botHeading);

        // Denominator is the largest motor power (absolute value) or 1
        // This ensures all the powers maintain the same ratio,
        // but only if at least one is out of the range [-1, 1]
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
        double frontLeftPower = (y + x + rx) / denominator;
        double backLeftPower = (y  - x + rx) / denominator;
        double frontRightPower = (y - x - rx) / denominator;
        double backRightPower = (y + x - rx) / denominator;

        topleft.setPower(frontLeftPower);
        bottomleft.setPower(-backLeftPower);
        bottomright.setPower(frontRightPower);
       topright.setPower(backRightPower);
    }




    }