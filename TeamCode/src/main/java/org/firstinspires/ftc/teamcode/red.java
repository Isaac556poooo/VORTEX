package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Mecanum TeleOp Test", group = "Test")
public class red extends LinearOpMode {

    private DcMotor intakeMotor;
    private DcMotor flywheelmotor;
    private DcMotor FLmotor;
    private DcMotor FRmotor;
    private DcMotor BLmotor;
    private DcMotor BRmotor;
    private DcMotor directionmotor;
    @Override
    public void runOpMode() {
        FLmotor = hardwareMap.get(DcMotor.class, "motor2");
        FRmotor = hardwareMap.get(DcMotor.class, "motor0");
        BRmotor = hardwareMap.get(DcMotor.class, "motor1");
        BLmotor = hardwareMap.get(DcMotor.class, "motor3");
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        flywheelmotor = hardwareMap.get(DcMotor.class, "turretMotor");
        directionmotor = hardwareMap.get(DcMotor.class, "shooterMotor");

        FRmotor.setDirection(DcMotorSimple.Direction.REVERSE);
        FLmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        BLmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        BRmotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheelmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        directionmotor.setDirection(DcMotorSimple.Direction.FORWARD);

        // Toggle state variables for Intake Mode
        boolean intakeMode = false;
        boolean lastAButton = false;

        waitForStart();

        while (opModeIsActive()) {
            // intake
            boolean currentAButton = gamepad2.a;
            if (currentAButton && !lastAButton) {
                intakeMode = !intakeMode;
            }
            lastAButton = currentAButton;

            String intakeStatus;
            if (gamepad2.b) {
                // Priority override: spin backward while 'B' is held down
                intakeMotor.setPower(-0.9);
                intakeStatus = "REVERSE (UNJAM)";
            } else if (intakeMode) {
                intakeMotor.setPower(0.9);
                intakeStatus = "ON";
            } else {
                intakeMotor.setPower(0.0);
                intakeStatus = "OFF";
            }
            //flywheel
            flywheelmotor.setPower(gamepad2.right_trigger);
            //kdhlHDIahsdoahUSHa

            // --- 2. Mecanum Drive Controls ---
            double rx = gamepad2.left_stick_x;
            double y  = -gamepad2.left_stick_y;
            double x  = gamepad2.right_stick_x;

            double theta = Math.atan2(y, x);
            double power = Math.hypot(x, y);

            double sin = Math.sin(theta - Math.PI / 4);
            double cos = Math.cos(theta - Math.PI / 4);
            double max = Math.max(Math.abs(sin), Math.abs(cos));

            double frontLeftPower  = (max == 0) ? rx  : (power * cos / max + rx);
            double frontRightPower = (max == 0) ? -rx : (power * sin / max - rx);
            double backLeftPower   = (max == 0) ? rx  : (power * sin / max + rx);
            double backRightPower  = (max == 0) ? -rx : (power * cos / max - rx);

            if ((power + Math.abs(rx)) > 1.0) {
                double scale = power + Math.abs(rx);
                frontLeftPower  /= scale;
                frontRightPower /= scale;
                backLeftPower   /= scale;
                backRightPower  /= scale;
            }

            FLmotor.setPower(frontLeftPower);
            FRmotor.setPower(frontRightPower);
            BLmotor.setPower(backLeftPower);
            BRmotor.setPower(backRightPower);

            //flywheel motor


            // Show live intake state on the Driver Hub
            telemetry.addData("Intake Status", intakeStatus);
            telemetry.update();


        }
    }
}
