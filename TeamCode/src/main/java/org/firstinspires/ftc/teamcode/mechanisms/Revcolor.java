package org.firstinspires.ftc.teamcode.mechanisms;

import android.graphics.Color;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.SwitchableLight;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Revcolor {

    private NormalizedColorSensor colorSensor;
    private final float[] hsvValues = new float[3];

    public enum DetectedColor {
        RED, YELLOW, BLUE, UNKNOWN
    }

    public void init(HardwareMap hwMap) {
        colorSensor = hwMap.get(NormalizedColorSensor.class, "color_sensor");

        // Turn on the onboard LED if supported for consistent readings
        if (colorSensor instanceof SwitchableLight) {
            ((SwitchableLight) colorSensor).enableLight(true);
        }

        // Increase gain if readings are too dim (adjust between 2.0f and 16.0f as needed)
        colorSensor.setGain(2.0f);
    }

    public DetectedColor getDetectedColor(Telemetry telemetry) {
        NormalizedRGBA colors = colorSensor.getNormalizedColors();

        Color.colorToHSV(colors.toColor(), hsvValues);
        float hue = hsvValues[0];        // 0 to 360
        float saturation = hsvValues[1]; // 0 to 1
        float value = hsvValues[2];      // 0 to 1

        if (telemetry != null) {
            telemetry.addData("Alpha", "%.3f", colors.alpha);
            telemetry.addData("Hue", "%.1f", hue);
            telemetry.addData("Saturation", "%.3f", saturation);
            telemetry.addData("Value", "%.3f", value);
        }

        // Ignore readings when nothing is close enough to the sensor
        if (colors.alpha < 0.005 || saturation < 0.25) {
            return DetectedColor.UNKNOWN;
        }

        // Hue ranges: Red (~0-25 or 335-360), Yellow (~40-75), Blue (~190-250)
        if (hue < 25 || hue > 335) {
            return DetectedColor.RED;
        } else if (hue >= 40 && hue <= 75) {
            return DetectedColor.YELLOW;
        } else if (hue >= 190 && hue <= 250) {
            return DetectedColor.BLUE;
        }

        return DetectedColor.UNKNOWN;
    }
}
