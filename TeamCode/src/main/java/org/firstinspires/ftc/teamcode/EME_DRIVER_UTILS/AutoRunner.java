/*package org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS;

import static java.io.File.separator;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Scanner;

@Autonomous(name = "Auto Runner", group = "enigma")
public class AutoRunner extends LinearOpMode {
    public int mouseLocation = 0;
    File folder = new File(System.getProperty("user.dir") + separator + "sdcard" + separator + "FIRST" + separator + "autos");
    private ArrayList<String> autos = new ArrayList<>();
    private String[] autoFiles;
    private boolean wasConfirmed = false;

    private boolean confirmation() {
        try {
            while (opModeInInit()) {
                telemetry.addData("do you actually want to run this auto ", autos.get(mouseLocation));
                telemetry.addLine("press start to confirm.");
                telemetry.addLine("press back to cancel.");
                try (Scanner fileReader = new Scanner(new File(folder, autos.get(mouseLocation)))) {
                    while (fileReader.hasNextLine() && opModeInInit()) {
                        telemetry.addLine(fileReader.nextLine());
                    }
                }
                if (gamepad1.start) {
                    return true;
                } else if (gamepad1.back) {
                    return false;
                }
                telemetry.update();
            }
        } catch (Exception e) {
            while (!gamepad1.a) {
                telemetry.addLine(TelemetryManager.exceptionPrintout(e));
                telemetry.update();
            }
        }
        return false;
    }

    public void runOpMode() {
        try {
            ConfigManager.startConfigManager("Config.yml", hardwareMap);
            HardwareManager.startHardwareManager(hardwareMap, ConfigManager.config.get("limelight") != null);
            //TelemetryManager.startTelemetryManager(telemetry);
            GamepadManager.startGamepadManager(gamepad1, gamepad2);
        } catch (Exception e) {
            while (!gamepad1.a) {
                telemetry.addLine(TelemetryManager.exceptionPrintout(e));
                telemetry.update();
            }
        }
        autoFiles = folder.list();

        for (int j = 0; j < autoFiles.length; j++) {
            boolean wasAdded = false;
            for (int i = 0; i < autos.size(); i++) {
                if (autos.get(i).compareTo(autoFiles[j]) > 0) {
                    autos.add(i, autoFiles[j]);
                    wasAdded = true;
                    break;
                }
            }
            if (!wasAdded) {
                autos.add(autoFiles[j]);
            }
        }

        while (opModeInInit()) {
            //mouse up
            if (gamepad1.yWasPressed() && mouseLocation != 0) {
                mouseLocation--;
                //mouse down
            } else if (gamepad1.aWasPressed() && mouseLocation != autos.size() - 1) {
                mouseLocation++;
            }

            for (int k = 0; k < autos.size(); k++) {
                if (mouseLocation == k) {
                    telemetry.addLine("->" + autos.get(k));
                } else {
                    telemetry.addLine(autos.get(k));
                }
            }
            if (gamepad1.right_bumper || gamepad1.left_bumper) {
                if (confirmation()) {
                    wasConfirmed = true;
                    telemetry.addLine("You confirmed yes");
                    telemetry.update();
                    break;
                }
            }
            telemetry.update();
        }
        telemetry.addLine("ready to start");
        telemetry.update();
        waitForStart();
        telemetry.update();
        if (autos.isEmpty()) {
            while (opModeIsActive() && !gamepad1.a) {
                telemetry.addLine("you have no autos");
                telemetry.update();
            }
            return;
        }else if(!wasConfirmed){
            while(opModeIsActive() && !gamepad1.a){
                telemetry.addLine("you have not confirmed any autos");
                telemetry.update();
            }
            return;
        }
        try (Scanner fileReader = new Scanner(new File(folder, autos.get(mouseLocation)))) {
            Field[] tempCommands = Class.forName(ConfigManager.config.get("commandContainer")).getDeclaredFields();
            ArrayList<Field> autoCommands = new ArrayList<>();
                for (Field currentCommand : tempCommands) {
                    if (currentCommand.getType().getName().endsWith("AutoCommand")) {
                        autoCommands.add(currentCommand);
                    }
                }
            while (fileReader.hasNextLine() && opModeIsActive()) {
                String currentLine = fileReader.nextLine();
                String currentCommandName = currentLine.substring(0, currentLine.indexOf("("));
                for (Field command:autoCommands) {
                    if (command.getName().equals(currentCommandName)) {
                        AutoCommands.AutoCommand realCommand = (AutoCommands.AutoCommand) command.get(null);
                        String[] splitString = currentLine.split("next ");
                        String strExtraLinesToRun = splitString[splitString.length - 1].replaceFirst(" command", "");
                        strExtraLinesToRun = strExtraLinesToRun.replaceFirst("s", "");
                        int intExtraLinesToRun;
                        try {
                            intExtraLinesToRun = Integer.parseInt(strExtraLinesToRun);
                        } catch (NumberFormatException e) {
                            intExtraLinesToRun = 0;
                        }
                        if (intExtraLinesToRun == 0) {
                            while (!realCommand.run(currentLine) && opModeIsActive()){
                                TelemetryManager.addOneTime(currentLine);
                                TelemetryManager.update();
                            }
                        } else {
                            ArrayList<AutoCommands.AutoCommand> parallelCommands = new ArrayList<>();
                            ArrayList<String> parallelKnowledge = new ArrayList<>();
                            for (int i = 0; i < intExtraLinesToRun && fileReader.hasNextLine(); i++) {
                                String parallelCommandLine = fileReader.nextLine();
                                String parallelCommandName = parallelCommandLine.substring(0, parallelCommandLine.indexOf("("));
                                for (Field parallelCommand:autoCommands) {
                                    if (command.getName().equals(parallelCommandName)) {
                                        parallelCommands.add((AutoCommands.AutoCommand) parallelCommand.get(null));
                                        parallelKnowledge.add(parallelCommandLine);
                                    }
                                }
                            }
                            while (!realCommand.run(currentLine) && opModeIsActive()) {
                                for (int k = 0; k < parallelCommands.size(); k++) {
                                    parallelCommands.get(k).run(parallelKnowledge.get(k));
                                }
                                TelemetryManager.addOneTime(currentLine);
                                TelemetryManager.update();
                            }
                        }
                        break;
                    }
                }
            }
        } catch (Exception e) {
            while (!gamepad1.a) {
                telemetry.addLine(TelemetryManager.exceptionPrintout(e));
                telemetry.update();
            }
        }
    }
}
*/