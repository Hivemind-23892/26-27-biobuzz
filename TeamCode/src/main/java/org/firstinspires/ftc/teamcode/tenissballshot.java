package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad2;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.opMode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;


@TeleOp
public class tenissballshot extends OpMode {

    private DcMotor tenissball; // linearSlideMotor0


    public void init() {
        // DC motors
       tenissball = hardwareMap.get(DcMotor.class, "teniss");
       tenissball.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        tenissball.setDirection(DcMotorSimple.Direction.REVERSE);

    }


    public void loop() {
        // Check if the B button on gamepad 2 is pressed
        if (gamepad2.a) {
           tenissball.setPower(1.0); // Full speed intake
        }
        // Stop the motor when the button is not pressed
        else {
            tenissball.setPower(0.0);
        }
    }
}














