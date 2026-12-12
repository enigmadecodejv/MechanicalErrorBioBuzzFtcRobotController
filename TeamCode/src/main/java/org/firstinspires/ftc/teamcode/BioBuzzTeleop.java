package org.firstinspires.ftc.teamcode;

import static java.io.File.separator;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.ConfigManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.GamepadManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.HardwareManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.ManualDrive;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.PedroManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.TelemetryManager;

import java.io.File;
import java.util.Arrays;
import java.util.Scanner;


@TeleOp(name = "BioBuzzTeleop", group = "MechanicalError")
public class BioBuzzTeleop extends LinearOpMode {
    public static double outtakeKp = 0; public static double outtakeKi = 0; public static double outtakeKd = 0; public static double outtakeKf = 0;
    public static double[] autoAlignCoeffs = {0,0,0,0};

    public static final int[] redGoalTippedTags = {30,31,32,33};
    public static final int[] redGoalNotTippedTags = {34,35,36,37};
    public static final int[] blueGoalTippedTags = {38,39,40,41};
    public static final int[] blueGoalNotTippedTags = {42,43,44,45};

    public static final Pose redGoalFlowerPose = new Pose(0,0,0);
    public static final Pose redGoalNonFlowerPose = new Pose(0,0,0);
    public static final Pose blueGoalFlowerPose = new Pose(0,0,0);
    public static final Pose blueGoalNonFlowerPose = new Pose(0,0,0);

    public boolean redSide = false;
    public final boolean hasTurret = false;

    public ManualDrive drive;
    public Intake intake;
    public BioBuzzOuttake outtake;
    public PedroManager pedro;
    //public VisionManager vision;
    public void runOpMode(){
        String[] servoStrings;
        if(hasTurret){
            servoStrings = new String[]{"turret", "frontGate", "backGate", "flower0", "flower1"};
        }else{
            servoStrings = new String[]{"frontGate", "backGate", "flower0", "flower1"};
        }
        try {
            //TelemetryManager.startTelemetryManager(telemetry);
            ConfigManager.startConfigManager("Config.yml", hardwareMap);

            GamepadManager.startGamepadManager(gamepad1, gamepad2);
            HardwareManager.startHardwareManager(hardwareMap, ConfigManager.config.get("limelight") != null, new String[]{"outtake", "frontIntake", "backIntake", "transfer"}, servoStrings);

            drive = new ManualDrive();
            intake = new Intake();
            outtake = new BioBuzzOuttake(outtakeKp, outtakeKi, outtakeKd, outtakeKf, hasTurret);
            //vision = new VisionManager(drive, new PIDFController(autoAlignCoeffs[0], autoAlignCoeffs[1], autoAlignCoeffs[2], autoAlignCoeffs[3]));
            File positionFile = new File(System.getProperty("user.dir") + separator + "sdcard" + separator + "FIRST" + separator + "Position.txt");
            if(positionFile.exists()) {
                try (Scanner reader = new Scanner(positionFile)) {
                    String[] position = reader.nextLine().split(", ");
                    pedro = new PedroManager(Double.parseDouble(position[0]), Double.parseDouble(position[1]), Double.parseDouble(position[2]), hardwareMap);
                }
            }else{
                pedro = new PedroManager(0,0,0,hardwareMap);
            }
        }catch(Exception e){
            while(opModeInInit() && !gamepad1.a){
                telemetry.addLine("Press gamepad1.a to continue");
                telemetry.addLine("An error occurred in the init sequence:");
                telemetry.addLine(TelemetryManager.exceptionPrintout(e));
                telemetry.update();
            }
        }
        try {
            while (opModeInInit()) {
                if(GamepadManager.getOutBool("isRedSide")){
                    redSide = true;
                }else if(GamepadManager.getOutBool("isBlueSide")){
                    redSide = false;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        waitForStart();
        double lastOuttakeKp = outtakeKp; double lastOuttakeKi = outtakeKi; double lastOuttakeKd = outtakeKd; double lastOuttakeKf = outtakeKf;
        while(opModeIsActive()){
            try {
                /*if(lastOuttakeKp != outtakeKp || lastOuttakeKi != outtakeKi || lastOuttakeKd != outtakeKd || lastOuttakeKf != outtakeKf){
                    TelemetryManager.add("Outtake coeffs have changed from");
                    TelemetryManager.add("Kp", lastOuttakeKp);
                    TelemetryManager.add("Ki", lastOuttakeKi);
                    TelemetryManager.addOneTime("Kd", lastOuttakeKd);
                    TelemetryManager.addOneTime("Kf", lastOuttakeKf);
                    outtake.pidf = new PIDFController(lastOuttakeKp, lastOuttakeKi, lastOuttakeKd, lastOuttakeKf);
                }*/


                /*int[] tags = null;
                Pose goalPose;
                if(GamepadManager.getOutBool("autoAlign")){
                    if(redSide){
                        Boolean goalIsTipped = vision.redGoalIsTipped();
                        if(goalIsTipped != null && goalIsTipped.booleanValue()){
                            tags = redGoalTippedTags;
                            goalPose = redGoalFlowerPose;
                        }else{
                            tags = redGoalNotTippedTags;
                            goalPose = redGoalNonFlowerPose;
                        }
                    }else{
                        Boolean goalIsTipped = vision.blueGoalIsTipped();
                        if(goalIsTipped != null && goalIsTipped.booleanValue()){
                            tags = blueGoalTippedTags;
                            goalPose = blueGoalFlowerPose;
                        }else{
                            tags = blueGoalNotTippedTags;
                            goalPose = blueGoalNonFlowerPose;
                        }
                    }
                    if(!hasTurret){
                        Pose robotPose = pedro.robot.getPosition();
                        if(vision.limelight.getDX() == Double.NaN){
                            pedro.setPosition(robotPose.x, robotPose.y, goalPose.getHeading());
                        }else{
                            pedro.setPosition(robotPose.x, robotPose.y, robotPose.getHeading() + vision.limelight.getDX())
                        }
                    }else{
                        if(vision.limelight.getDX() == Double.NaN){
                            outtake.turretTo(goalPose.getHeading() - pedro.robot.getPosition().getHeading());
                        }
                        outtake.turretTo(vision.limelight.getDX(tags));
                    }
                }else {*/
                drive.runWheels();
                //}
                intake.intake();
                outtake.outtake();
                if(GamepadManager.getOutBool("localize")){
                    //pedro.robot.setPose(vision.localize());
                }
            }catch (Exception e){
                while(opModeIsActive() && !gamepad1.a){
                    telemetry.addLine("Press gamepad1.a to continue");
                    telemetry.addLine("An error occurred in the run sequence:");
                    telemetry.addLine(TelemetryManager.exceptionPrintout(e));
                    telemetry.update();
                }
            }
            //TelemetryManager.addOneTime("Outtake Kp", outtakeKp);
            //TelemetryManager.addOneTime("Outtake Ki", outtakeKi);
            //TelemetryManager.addOneTime("Outtake Kd", outtakeKd);
            //TelemetryManager.addOneTime("Outtake Kf", outtakeKf);
            lastOuttakeKp = outtakeKp; lastOuttakeKi = outtakeKi; lastOuttakeKd = outtakeKd; lastOuttakeKf = outtakeKf;
            //TelemetryManager.update();
        }
    }
}
