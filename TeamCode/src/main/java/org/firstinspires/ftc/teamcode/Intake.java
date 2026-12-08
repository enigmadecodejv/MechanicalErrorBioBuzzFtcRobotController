package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.HardwareManager;

public class Intake {
    DcMotor intakeRight;
    DcMotor intakeLeft;
    public static double power = 0.5;
    public Intake(DcMotor intakeRight, DcMotor intakeLeft){
        this.intakeRight = intakeRight;
        this.intakeLeft = intakeLeft;
    }
    public Intake(){
        this(HardwareManager.getMotor("intakeRight"), HardwareManager.getMotor("intakeLeft"));
    }
    public void intakeRight(double power){
        if(power < 1.0 && power > -1.0) {
            intakeRight.setPower(power);
        }else{
            intakeRight.setPower(power/Math.abs(power));
        }
    }
    public void intakeRight(){
        intakeRight(power);
    }
    public void intakeLeft(double power){
        if(power < 1.0 && power > -1.0){
            intakeLeft.setPower(power);
        }else{
            intakeLeft.setPower(power/Math.abs(power));
        }
    }
    public void intakeLeft(){
        intakeLeft(power);
    }
}
