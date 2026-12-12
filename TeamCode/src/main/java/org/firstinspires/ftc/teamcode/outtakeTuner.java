package org.firstinspires.ftc.teamcode;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.ConfigManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.GamepadManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.HardwareManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.TelemetryManager;

@Configurable
@TeleOp(group = "ME", name = "outtakeTuner")
public class outtakeTuner extends LinearOpMode {
    public static double[] coeffs = {1,0,0,0};
    public BioBuzzOuttake outtake;
    public void runOpMode(){
        try {
            ConfigManager.startConfigManager("Config.yml", hardwareMap);
            GamepadManager.startGamepadManager(gamepad1,gamepad2);
            HardwareManager.startHardwareManager(hardwareMap, false, new String[]{"outtake"}, null);
            TelemetryManager.startTelemetryManager(telemetry);
            outtake = new BioBuzzOuttake(coeffs[0], coeffs[1], coeffs[2], coeffs[3], false);
        }catch (Exception e){

        }
        waitForStart();
        double lastOuttakeKp = coeffs[0]; double lastOuttakeKi = coeffs[1]; double lastOuttakeKd = coeffs[2]; double lastOuttakeKf = coeffs[3];
        while (opModeIsActive()){
            if(lastOuttakeKp != coeffs[0] || lastOuttakeKi != coeffs[1] || lastOuttakeKd != coeffs[2] || lastOuttakeKf != coeffs[3]){
                TelemetryManager.add("Outtake coeffs have changed from");
                TelemetryManager.add("Kp", lastOuttakeKp);
                TelemetryManager.add("Ki", lastOuttakeKi);
                TelemetryManager.addOneTime("Kd", lastOuttakeKd);
                TelemetryManager.addOneTime("Kf", lastOuttakeKf);
                outtake.pidf = new PIDFController(lastOuttakeKp, lastOuttakeKi, lastOuttakeKd, lastOuttakeKf);
            }
            outtake.outtake(false,false);
            TelemetryManager.addOneTime("Outtake Kp", coeffs[0]);
            TelemetryManager.addOneTime("Outtake Ki", coeffs[1]);
            TelemetryManager.addOneTime("Outtake Kd", coeffs[2]);
            TelemetryManager.addOneTime("Outtake Kf", coeffs[3]);
            lastOuttakeKp = coeffs[0]; lastOuttakeKi = coeffs[1]; lastOuttakeKd = coeffs[2]; lastOuttakeKf = coeffs[3];
            TelemetryManager.update();
        }
    }
}
