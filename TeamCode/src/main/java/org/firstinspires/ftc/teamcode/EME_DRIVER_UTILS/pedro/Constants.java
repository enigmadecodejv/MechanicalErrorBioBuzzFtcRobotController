package org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.EME_DRIVER_UTILS.ConfigManager;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
    private static DcMotorSimple.Direction isReversed(String name){
        if(ConfigManager.config.get(name + "Reversed").equals("T")){
            return DcMotorSimple.Direction.REVERSE;
        }else if(ConfigManager.config.get(name + "Reversed").equals("F")){
            return DcMotorSimple.Direction.FORWARD;
        }else{
            throw new NullPointerException("Please put your motors' reversals in your config");
        }
    }
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set(ConfigManager.config.get("FrontLeft"));
        c.frontRightName.set(ConfigManager.config.get("FrontRight"));
        c.backLeftName.set(ConfigManager.config.get("BackLeft"));
        c.backRightName.set(ConfigManager.config.get("BackRight"));
        c.frontLeftDirection.set(isReversed("FrontLeft"));
        c.frontRightDirection.set(isReversed("FrontRight"));
        c.backLeftDirection.set(isReversed("BackLeft"));
        c.backRightDirection.set(isReversed("BackRight"));
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(0.7356722523846965);
        c.yPodOffset.set(-2.53493782103531);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.647617102748481);
                Controller secondaryTranslationalForward = Controller.proportional(0.23927721481787406);
                Controller primaryTranslationalLateral = Controller.proportional(0.29663156750507075);
                Controller secondaryTranslationalLateral = Controller.proportional(0.10959743805166208);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01603760032015386));
                c.brake.set(Controller.proportionalFeedforward(0.013631960272130782));

                c.headingFeedback.set(Controller.proportional(3.889856749270907));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.039579371752527466, 0.018810055520079496));

                c.linearBrakeCoefficients.set(Matrix.diag(0.1270977090126735, 0.08979896712238801));
                c.quadraticBrakeCoefficients.set(Matrix.diag(9.558266398590066E-4, 0.0017177658203132266));

                c.maxAchievableForwardVelocity.set(63.549196614928704);
                c.maxAchievableStrafeVelocity.set(43.30251238735993);
                c.naturalForwardDeceleration.set(36.45567442128511);
                c.naturalStrafeDeceleration.set(51.276622462428094);
            }
    );
}