package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.TouchSensor;



public class Testdrive extends OpMode {
    private IMU imu;
    private DcMotor topleft; // linearSlideMotor0
    private DcMotor topright;
    private DcMotor bottomright;
    private DcMotor bottomleft;
    private DigitalChannel touchSensor;

    @Override

    public void init() {

        // DC motors
        topleft = hardwareMap.get(DcMotor.class, "topleft");
        topleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        topright = hardwareMap.get(DcMotor.class, "topright");
        topright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        bottomleft = hardwareMap.get(DcMotor.class, "bottomleft");
        bottomleft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        bottomright = hardwareMap.get(DcMotor.class, "bottomright");
        bottomright.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Standard left side reversal
        topleft.setDirection(DcMotorSimple.Direction.FORWARD);
        bottomleft.setDirection(DcMotorSimple.Direction.FORWARD);
        topright.setDirection(DcMotorSimple.Direction.REVERSE);
        bottomright.setDirection(DcMotorSimple.Direction.REVERSE);

        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot RevOrientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);

        imu.initialize(new IMU .Parameters(RevOrientation));

        touchSensor = hardwareMap.get(DigitalChannel.class, "TouchSensor");
        touchSensor.setMode(DigitalChannel.Mode.INPUT);


    }

   @Override
public void loop(){
        topleft.setPower(gamepad1.left_stick_y);
       topright.setPower(gamepad1.right_stick_y);
       bottomleft.setPower(-gamepad1.left_stick_y);
       bottomright.setPower(-gamepad1.right_stick_y);

    }

    public void setMotorSpeed(double speed) {
        // accepts values from  -1.0 = 1.0

        topleft.setPower(speed);
        topright.setPower(speed);
        bottomleft.setPower(speed);
        bottomright.setPower(speed);


    }



}







