package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.mechanisms.Revcolor;


public class ColorSensorTest extends OpMode {
    Revcolor bench = new Revcolor();

    @Override
    public void init() {
        bench.init(hardwareMap);
    }

    @Override
    public void loop() {
        bench.getDetectedColor(telemetry); // Fixed typo (removed extra 'c')
        telemetry.update(); // Added so telemetry displays on Driver Station
    }
}