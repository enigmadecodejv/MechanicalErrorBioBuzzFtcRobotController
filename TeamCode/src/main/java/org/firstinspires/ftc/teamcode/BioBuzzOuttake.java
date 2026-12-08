package org.firstinspires.ftc.teamcode;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.arcrobotics.ftclib.hardware.motors.Motor;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.ConfigManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.GamepadManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.HardwareManager;

@Configurable
public class BioBuzzOuttake {
    public DcMotorEx outtakeMotor;
    public DcMotor transfer;
    public Servo turretServo;
    public Motor.Encoder turretEncoder;
    public Servo frontGate;
    public Servo backGate;
    public PIDFController pidf;
    public double lastEncoderPosition = 0;
    private double turretPosition = 0;
    public static double rotNums;
    public static double turretMargin;
    public static double gateOpen = 0;
    public static double gateClosed = 0.25;
    public static double transferPower = 0.8;
    public static double outtakeVelocity = 1000;

    public double positionToHeadTo = 0;
    public BioBuzzOuttake(double Kp, double Ki, double Kd, double Kf, boolean hasTurret){
        pidf = new PIDFController(Kp, Ki, Kd, Kf);
        outtakeMotor = HardwareManager.hardwareMap.get(DcMotorEx.class, ConfigManager.config.get("outtake"));
        transfer = HardwareManager.getMotor("transfer");
        if(hasTurret) {
            turretServo = HardwareManager.getServo("turret");
            turretEncoder = HardwareManager.hardwareMap.get(Motor.Encoder.class, ConfigManager.config.get("turretEncoder"));
        }
        frontGate = HardwareManager.getServo("frontGate");
        backGate = HardwareManager.getServo("backGate");
    }
    public BioBuzzOuttake(double Kp, double Ki, double Kd, double Kf, double turretPosition, boolean hasTurret){
        this(Kp, Ki, Kd, Kf, hasTurret);
        this.turretPosition = turretPosition;
    }
    public void runOuttake(double velocity){
        outtakeMotor.setPower(pidf.calculate(outtakeMotor.getVelocity(), velocity));
    }
    /*public void addToEncoderPosition(double add){
        if(Double.isNaN(add)){
            return;
        }
        for(int i = 0; turretEncoder.getPosition() + add > noRotMax; add -= 1);
        for(int i = 0; turretEncoder.getPosition() + add < noRotMin; add += 1);
        turretServo.setPosition(turretEncoder.getPosition() + add);
    }
    public void addToPosition(double add){

    }
    public void turretTo(double toPosition){
        if(Double.isNaN(toPosition)){
            return;
        }
        for(int i = 0; toPosition > 1.0; toPosition -= 1);
        for(int i = 0; toPosition < 0; toPosition -= 1);
        if(turretPosition < toPosition){
            addToPosition(0.01);
        }else if(turretPosition > toPosition){
            addToPosition(-0.01);
        }
    }*/
    public void setTurretPosition(double heading/*in radians*/){
        positionToHeadTo = heading;
    }
    public void openFrontGate(){
        frontGate.setPosition(gateOpen);
    }
    public void closeFrontGate(){
        frontGate.setPosition(gateClosed);
    }
    public void openBackGate(){
        backGate.setPosition(gateOpen);
    }
    public void closeBackGate(){
        backGate.setPosition(gateClosed);
    }
    public void transfer(){
        transfer.setPower(transferPower);
    }
    public void outtake(boolean openFrontGate, boolean openBackGate){
        runOuttake(outtakeVelocity);
        if(openFrontGate){
            openFrontGate();
            transfer();
        }else{
            closeFrontGate();
        }
        if(openBackGate){
            openBackGate();
            transfer();
        }else{
            closeBackGate();
        }
    }
    public void update(){
        turretPosition += (turretEncoder.getPosition() - lastEncoderPosition);
        lastEncoderPosition = turretEncoder.getPosition();

    }
    public void outtake() throws IllegalAccessException{
        outtake(GamepadManager.getOutBool("openFrontGate"), GamepadManager.getOutBool("openBackGate"));
    }
}
