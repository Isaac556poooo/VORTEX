package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "flywheel test", group = "Test")
public class intaketest extends LinearOpMode {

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
        flywheelmotor = hardwareMap.get(DcMotor.class, "turretMotor"); // Check note below if your flywheel is actually "shooterMotor"
        directionmotor = hardwareMap.get(DcMotor.class, "shooterMotor");

        FRmotor.setDirection(DcMotorSimple.Direction.REVERSE);
        FLmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        BLmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        BRmotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheelmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        directionmotor.setDirection(DcMotorSimple.Direction.FORWARD);

        // Let the flywheel coast down smoothly instead of slamming brakes when stopped
        flywheelmotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Flywheel state & button edge-detection variables
        boolean flywheelRunning = false;
        double flywheelPower = 1.0; // Starts at 1.00 power

        boolean lastAButton = false;
        boolean lastXButton = false;
        boolean lastBButton = false;

        waitForStart();

        while (opModeIsActive()) {
            // --- 1. Flywheel Motor Test Controls (Gamepad 2) ---
            boolean currentAButton = gamepad2.a;
            boolean currentXButton = gamepad2.x;
            boolean currentBButton = gamepad2.b;

            // Press A to START or CLOSE (stop) the flywheel
            if (currentAButton && !lastAButton) {
                flywheelRunning = !flywheelRunning;
                // Uncomment the line below if you want pressing A to ALWAYS reset power back to 1.00:
                // if (flywheelRunning) flywheelPower = 1.0;
            }

            // Press X to decrease power by 0.05
            if (currentXButton && !lastXButton) {
                flywheelPower = Math.round((flywheelPower - 0.05) * 100.0) / 100.0;
                flywheelPower = Range.clip(flywheelPower, -1.0, 1.0);
            }

            // Press B to increase power by 0.05
            if (currentBButton && !lastBButton) {
                flywheelPower = Math.round((flywheelPower + 0.05) * 100.0) / 100.0;
                flywheelPower = Range.clip(flywheelPower, -1.0, 1.0);
            }

            // Update previous button states so 1 press = 1 step of 0.05
            lastAButton = currentAButton;
            lastXButton = currentXButton;
            lastBButton = currentBButton;

            // Apply power to the flywheel motor
            String flywheelStatus;
            if (flywheelRunning) {
                flywheelmotor.setPower(flywheelPower);
                flywheelStatus = "RUNNING (Press A to Close)";
            } else {
                flywheelmotor.setPower(0.0);
                flywheelStatus = "CLOSED / STOPPED (Press A to Start)";
            }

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

            // --- 3. Driver Hub Telemetry ---
            telemetry.addData("Flywheel Status", flywheelStatus);
            telemetry.addData("Flywheel Power Index", "%.2f", flywheelPower);
            telemetry.addData("Applied Flywheel Power", "%.2f", flywheelmotor.getPower());
            telemetry.update();
        }
    }
}
