package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.util.List;

@Autonomous
public class testdriveauto extends OpMode {
    private ElapsedTime runmotor = new ElapsedTime();
    private IMU imu;
    private MecanumDrive autodrive = new MecanumDrive();
    private  Intake intake = new Intake ();



    public void init() {
        autodrive.init(hardwareMap);
        intake.init();

        List<IMU> imus = hardwareMap.getAll(IMU.class);
        if (!imus.isEmpty()) {
            imu = imus.get(0);
            IMU.Parameters parameters = new IMU.Parameters(
                    new RevHubOrientationOnRobot(
                            RevHubOrientationOnRobot.LogoFacingDirection.UP,
                            RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
                    )
            );
            // Initialize Control Hub IMU for Field-Relative TeleOp


        } else {
            telemetry.addData("IMU Error", "No IMU found in active robot configuration");
        }
    }

    public void loop() {
        if (runmotor.seconds() < 1) {
            intake.run();
            //autodrive.driveRobotRelative(1, 0, 0);
        }
        else if (runmotor.seconds() < 3){}
        else if (runmotor.seconds() < 5){}
        else {
           intake.stop();
        }
    }

}

