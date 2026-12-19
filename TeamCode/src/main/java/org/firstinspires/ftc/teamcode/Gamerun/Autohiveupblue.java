package org.firstinspires.ftc.teamcode.Gamerun;

import android.graphics.Color;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.mechanisms.MecanumDrive;

@TeleOp(name = "BLUE Alliance ", group = "TeleOp")
public class  Autohiveupblue extends OpMode {

    // Drivetrain
    MecanumDrive drive = new MecanumDrive();
    double forward, strafe, rotate;

    private DcMotor topleft;
    private DcMotor topright;
    private DcMotor bottomleft;
    private DcMotor bottomright;

    // Mechanism hardware
    private TouchSensor touchSensor;
    private DcMotor outtake;
    private DcMotor intakeOuttake; // Handoff motor
    private DcMotor intake;

    // Color & Distance Sensor hardware
    private ColorSensor colorSensor;
    private DistanceSensor distanceSensor;
    private float[] hsvValues = new float[3];

    public enum GameElement {
        RED_NECTAR,
        BLUE_NECTAR,
        YELLOW_POLLEN,
        NONE
    }

    private ElapsedTime ejectTimer = new ElapsedTime();
    private boolean isEjecting = false;
    private static final double EJECT_DURATION_SEC = 0.4;

    @Override
    public void init() {

        drive.init(hardwareMap);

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

        // --- 3. COLOR SENSOR INITIALIZATION ---
        colorSensor = hardwareMap.get(ColorSensor.class, "colorSensor");
        distanceSensor = hardwareMap.get(DistanceSensor.class, "distanceSensor");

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
        // --- 1. COLOR SENSOR READING & CLASSIFICATION ---
        int red = colorSensor.red();
        int green = colorSensor.green();
        int blue = colorSensor.blue();

        Color.RGBToHSV(red * 8, green * 8, blue * 8, hsvValues);
        float hue = hsvValues[0];
        float saturation = hsvValues[1];

        float sum = red + green + blue;
        float normR = (sum > 0) ? (red / sum) : 0;
        float normG = (sum > 0) ? (green / sum) : 0;
        float normB = (sum > 0) ? (blue / sum) : 0;

        double distanceCm = distanceSensor.getDistance(DistanceUnit.CM);
        GameElement detectedElement = classifyElement(hue, saturation, normR, normG, normB, distanceCm);

        // --- 2. BLUE ALLIANCE RULE: SPIT OUT RED NECTAR ---
        if (detectedElement == GameElement.RED_NECTAR) {
            isEjecting = true;
            ejectTimer.reset();
        } else if (isEjecting && ejectTimer.seconds() >= EJECT_DURATION_SEC) {
            isEjecting = false;
        }

        // --- 3. MECHANISM CONTROLS ---
        boolean isPressed = touchSensor.isPressed();

        if (isEjecting) {
            // Spit out Red Nectar
            intake.setPower(1.0);
            intakeOuttake.setPower(1.0);
        } else {
            // Normal INTAKE -> Gamepad1 'A' (or Touch Sensor)
            if (gamepad1.a || isPressed) {
                intake.setPower(-1);
            } else {
                intake.setPower(0);
            }

            // Normal HANDOFF -> Gamepad1 'B' (or Touch Sensor)
            if (gamepad1.b || isPressed) {
                intakeOuttake.setPower(-1);
            } else {
                intakeOuttake.setPower(0);
            }
        }

        // OUTTAKE -> Gamepad1 'Y' (or Touch Sensor)
        if (gamepad1.y || isPressed) {
            outtake.setPower(0.5);
        } else {
            outtake.setPower(0);
        }

        // --- 4. TELEMETRY OUTPUT ---
        telemetry.addData("ALLIANCE", "BLUE (Spitting Out RED)");
        telemetry.addData("Status", isEjecting ? "SPITTING OUT RED!" : "Normal");
        telemetry.addData("Detected Element", detectedElement);
        telemetry.addData("Color Dist (cm)", "%.1f", distanceCm);
        telemetry.addData("Hue / Sat", "H:%.1f S:%.2f", hue, saturation);
        telemetry.addData("Touch Sensor", isPressed ? "Pressed!" : "Not Pressed");
        telemetry.addData("Outtake Ticks", outtake.getCurrentPosition());
        telemetry.update();

        // --- 5. DRIVETRAIN CONTROL ---
        topleft.setPower(gamepad1.left_stick_y);
        topright.setPower(gamepad1.right_stick_y);
        bottomleft.setPower(-gamepad1.left_stick_y);
        bottomright.setPower(-gamepad1.right_stick_y / 4);

        if (Math.abs(gamepad1.right_stick_y) > Math.abs(gamepad1.right_stick_x)) {
            forward = -gamepad1.right_stick_y;
            strafe = 0;
        } else {
            strafe = gamepad1.right_stick_x;
            forward = 0;
        }
        topleft.setPower(1);
        topright.setPower(1);
        bottomleft.setPower(1);
        bottomright.setPower(1);

        strafe += gamepad1.left_stick_x;
        forward -= gamepad1.left_stick_y;

        strafe = Math.max(Math.min(strafe, 1), -1);
        forward = Math.max(Math.min(forward, 1), -1);

        double left_trigger = gamepad1.left_trigger;
        double right_trigger = gamepad1.right_trigger;
        rotate = left_trigger - right_trigger;

        drive.driverFieldRelative(forward, strafe, rotate);
    }

    private GameElement classifyElement(float hue, float sat, float normR, float normG, float normB, double distCm) {
        if (distCm > 6.0 || sat < 0.35) {
            return GameElement.NONE;
        }

        if ((hue < 25 || hue > 335) && normR > 0.45) {
            return GameElement.RED_NECTAR;
        }

        if (hue >= 35 && hue <= 70 && normR > 0.35 && normG > 0.35) {
            return GameElement.YELLOW_POLLEN;
        }

        if (hue >= 190 && hue <= 260 && normB > 0.40) {
            return GameElement.BLUE_NECTAR;
        }

        return GameElement.NONE;
    }
}
