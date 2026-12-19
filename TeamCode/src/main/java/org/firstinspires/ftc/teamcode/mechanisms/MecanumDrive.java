package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
@Autonomous
public class MecanumDrive  {
    private ElapsedTime runmotor = new ElapsedTime();
    private DcMotor intake;
    public DcMotor topleft;
    public DcMotor topright;
    public DcMotor bottomleft;
    public DcMotor bottomright;
    private IMU imu;

    public void init(HardwareMap hardwareMap) {
        topleft = hardwareMap.get(DcMotor.class, "topleft");
        topright = hardwareMap.get(DcMotor.class, "topright");
        bottomleft = hardwareMap.get(DcMotor.class, "bottomleft");
        bottomright = hardwareMap.get(DcMotor.class, "bottomright");

        // Run with encoders for consistent speed
        topleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        topright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        bottomleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        bottomright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Lock wheels when power is 0
        topleft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        topright.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bottomleft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bottomright.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Reverse left side motors
        topleft.setDirection(DcMotorSimple.Direction.REVERSE);
        bottomleft.setDirection(DcMotorSimple.Direction.REVERSE);

        intake = hardwareMap.get(DcMotor.class, "Intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        // Initialize Control Hub IMU for Field-Relative TeleOp
        imu = hardwareMap.get(IMU.class, "imu");
        IMU.Parameters parameters = new IMU.Parameters(
                new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.UP,
                        RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
                )
        );
        imu.initialize(parameters);
    }

    /**
     * Robot-Relative Mecanum Drive (Best for Autonomous)
     */


    public void driveRobotRelative(double forward, double strafe, double rotate) {
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(rotate), 1);

        double frontLeftPower  = (forward + strafe + rotate) / denominator;
        double backLeftPower   = (forward - strafe + rotate) / denominator;
        double frontRightPower = (forward - strafe - rotate) / denominator;
        double backRightPower  = (forward + strafe - rotate) / denominator;

        topleft.setPower(frontLeftPower);
        bottomleft.setPower(backLeftPower);
        topright.setPower(frontRightPower);
        bottomright.setPower(backRightPower);

    }

    /**
     * Field-Relative Mecanum Drive (Used in your TeleOp)
     */

    public void driverFieldRelative(double forward, double strafe, double rotate) {
        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        // Rotate movement vector counter to robot heading
        double rotX = strafe * Math.cos(-botHeading) - forward * Math.sin(-botHeading);
        double rotY = strafe * Math.sin(-botHeading) + forward * Math.cos(-botHeading);

        // Counteract imperfect strafing
        rotX = rotX * 1.1;

        driveRobotRelative(rotY, rotX, rotate);
    }



    public void stop() {
        driveRobotRelative(1, 0, 0);
    }
}