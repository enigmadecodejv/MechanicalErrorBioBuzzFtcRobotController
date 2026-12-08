package org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS;


import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.io.File;
import java.io.FileWriter;

public class AutoCommands {
    private static PedroManager pedro;
    public static interface UI {
        public boolean runUI (Telemetry telemetry, HardwareMap hardwareMap, File autoFile);
    }
    public static interface BoolReturn {
        public boolean run(String knowledge);
    }
    public interface AutoCommand {
        public boolean runUI (Telemetry telemetry, HardwareMap hardwareMap, File autoFile);
        public boolean run(String knowledge);
    }
    /*public static class AutoCommand {
        private final UI UI;
        private final BoolReturn run;
        public AutoCommand (UI UI, BoolReturn run) {
            this.UI = UI;
            this.run = run;
        }
        public boolean UI (Telemetry telemetry, HardwareMap hardwareMap, File autoFile) {
            return UI.runUI (telemetry, hardwareMap, autoFile);
        }
        public boolean run(String knowledge) {return run.run(knowledge);}
    }*/
    public static final AutoCommand example = new AutoCommand(){
        public boolean runUI(Telemetry telemetry, HardwareMap hardwareMap, File autoFile){return true;}
        public boolean run(String knowledge){return true;}
    };
    /*for(Field command: AutoCommands.class.getDeclaredFields()){
        if(command.getGenericType().getTypeName() == "AutoCommand"){
            command.UI();
        }
    }
     */
    public static final AutoCommand move = new AutoCommand() {
        int numParallelCommands = 0;
        private Pose startPose = null;
        private String currentKnowledge = "";
        private boolean hasTimerBeenSet = false;
        public boolean runUI(Telemetry telemetry, HardwareMap hardwareMap, File autoFile) {
            try {
                if (pedro == null) {
                    pedro = new PedroManager(0, 0, 0, hardwareMap);
                }
                ManualDrive driver = new ManualDrive();
                telemetry.addLine("move menu");
                telemetry.addData("number of the commands after this one to run at the same time as it", numParallelCommands);
                driver.runWheels();
                if (GamepadManager.gamepad1.start) {
                    pedro.robot.setPose(PedroManager.convertToPose(0, 0, 0));
                }
                pedro.robot.update();
                telemetry.addLine(pedro.roundPose(pedro.getRobotPose(), 3).toString());
                if (GamepadManager.gamepad1.yWasPressed()) {
                    numParallelCommands++;
                } else if (GamepadManager.gamepad1.aWasPressed() && numParallelCommands > 0) {
                    numParallelCommands--;
                }
                if (GamepadManager.gamepad1.right_trigger > 0.25 || GamepadManager.gamepad1.left_trigger > 0.25) {
                    try (FileWriter fileWriter = new FileWriter(autoFile, true)) {
                        fileWriter.write(
                                "move" +
                                        PedroManager.roundPose(pedro.getRobotPose(), 3).toString() +
                                        " next " + numParallelCommands + " commands" +
                                        "\n"
                        );
                        numParallelCommands = 0;
                        return true;
                    }
                }
            } catch (Exception e) {
                telemetry.addLine(TelemetryManager.exceptionPrintout(e));
            }
            return false;
        }
        public boolean run(String knowledge) {
            Pose endLocation;
            String[] XYHeading = knowledge.substring(knowledge.indexOf("(") + 1, knowledge.indexOf(")")).split(", ");
            endLocation = new Pose(Double.parseDouble(XYHeading[0]), Double.parseDouble(XYHeading[1]), Double.parseDouble(XYHeading[2]));
            if (pedro == null) {
                pedro = new PedroManager(0, 0, 0, HardwareManager.hardwareMap);
            }
            if(!currentKnowledge.equals(knowledge)){
                startPose = pedro.getRobotPose();
                currentKnowledge = knowledge;
                hasTimerBeenSet = false;
            }

            pedro.goToPose(startPose, endLocation);
            pedro.robot.update();
            long timer = 0;
            if (pedro.robot.atParametricEnd()) {
                if (!hasTimerBeenSet) {
                    timer = System.currentTimeMillis();
                    hasTimerBeenSet = true;
                }
                if (timer + 100 > System.currentTimeMillis()) {
                    return false;
                }
                return true;
            } else {
                return false;
            }
        }
    };
}
