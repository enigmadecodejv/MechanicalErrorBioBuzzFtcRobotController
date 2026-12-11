package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.GamepadManager;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.HardwareManager;

import java.lang.reflect.InvocationTargetException;

public class Intake {
    DcMotor backIntake;
    DcMotor frontIntake;
    public static double power = 1.0;
    public Intake(DcMotor backIntake, DcMotor frontIntake){
        this.backIntake = backIntake;
        this.frontIntake = frontIntake;
    }
    public Intake() {
        this(HardwareManager.getMotor("backIntake"), HardwareManager.getMotor("frontIntake"));
    }
    public void intake() throws NoSuchFieldException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        if(GamepadManager.getOutBool("doIntakeBack")){
            intakeBack();
        }else{
            intakeBack(0);
        }
        if(GamepadManager.getOutBool("doIntakeFront")){
            intakeFront();
        }else{
            intakeFront(0);
        }
    }
    public void intakeFront(double power){
        if(power < 1.0 && power > -1.0) {
            frontIntake.setPower(power);
        }else{
            frontIntake.setPower(power/Math.abs(power));
        }
    }
    public void intakeFront(){
        intakeFront(power);
    }
    public void intakeBack(double power){
        if(power < 1.0 && power > -1.0){
            backIntake.setPower(power);
        }else{
            backIntake.setPower(power/Math.abs(power));
        }
    }
    public void intakeBack(){
        intakeBack(-power);
    }
}
