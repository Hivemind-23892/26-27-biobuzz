package org.firstinspires.ftc.teamcode.sensors;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import org.firstinspires.ftc.teamcode.mechanisms.Revcolor;

@TeleOp(name = "Sensors Only")
public class Sensorsonly extends OpMode {

    private TouchSensor touchSensor;
    private NormalizedColorSensor colorSensor;

    @Override
    public void init() {
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "color_sensor");
        colorSensor.setGain(5); // Boosts sensitivity so alpha isn't 0

        touchSensor = hardwareMap.get(TouchSensor.class, "touchsensor");
    }

    @Override
    public void loop() {
        boolean isPressed = touchSensor.isPressed(); // Fixed for TouchSensor
        telemetry.addData("touch_Sensor", isPressed ? "Pressed!" : "Not Pressed");

        Revcolor.DetectedColor currentColor = getDetectedColor();
        telemetry.addData("Detected Color", currentColor == null ? Revcolor.DetectedColor.UNKNOWN : currentColor);
        telemetry.update();
    }

    public Revcolor.DetectedColor getDetectedColor() {
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        telemetry.addData("Alpha", colors.alpha);

        if (colors.alpha == 0) {
            return Revcolor.DetectedColor.UNKNOWN;
        }

        float normRed = colors.red / colors.alpha;
        float normGreen = colors.green / colors.alpha;
        float normBlue = colors.blue / colors.alpha;

        telemetry.addData("Red", normRed);
        telemetry.addData("Green", normGreen);
        telemetry.addData("Blue", normBlue);

        if (normRed > 0.35 && normGreen < 0.4 && normBlue < 0.3) {
            return Revcolor.DetectedColor.RED;
        } else if (normRed > 0.35 && normGreen > 0.4 && normBlue < 0.3) {
            return Revcolor.DetectedColor.YELLOW;
        } else if (normRed < 0.2 && normGreen < 0.5 && normBlue > 0.5) {
            return Revcolor.DetectedColor.BLUE;
        } else {
            return Revcolor.DetectedColor.UNKNOWN;
        }
    }
}