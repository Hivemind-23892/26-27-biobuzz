package org.firstinspires.ftc.teamcode.sensors;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import org.firstinspires.ftc.teamcode.mechanisms.TestBench;


public class TouchSensorTest  {
    TestBench bench = new TestBench();


    public void init() {
        bench.init(hardwareMap);
    }

    public void loop() {
        String touchSensorState = "not pressed!";
        if (bench.getTouchSensorPressed()) {
            touchSensorState = "pressed!";
        }
        telemetry.addData("touch_Sensor_Test", touchSensorState);
        telemetry.update(); // Added so telemetry displays on Driver Station
    }
}