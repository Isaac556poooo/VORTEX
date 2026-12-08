package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp
public class test extends LinearOpMode {


    private Servo s3;
    private Servo s2;
    private Servo s1;
    private DcMotor releaseMotor;
    private DcMotor intakeMotor;
    private DcMotor FLmotor;
    private DcMotor FRmotor;
    private DcMotor BLmotor;
    private DcMotor BRmotor;

    @Override

    public void runOpMode(){
        FLmotor = hardwareMap.get(DcMotor.class, "motor2");
        FRmotor = hardwareMap.get(DcMotor.class, "motor0");
        BRmotor = hardwareMap.get(DcMotor.class, "motor1");
        BLmotor = hardwareMap.get(DcMotor.class, "motor3");
/*        intakeMotor = hardwareMap.get(DcMotor.class, "motor1");
        releaseMotor = hardwareMap.get(DcMotor.class, "motor0");
        s1 = hardwareMap.get(Servo.class, "motor2");
        s2 = hardwareMap.get(Servo.class, "motor3");
        s3 = hardwareMap.get(Servo.class, "exp2motor0");
        //this.localizer = new TwoDeadWheelLocalizer(hardwareMap, lazyImu.get(), PARAMS.inPerTick, pose);
*/
        FRmotor.setDirection(DcMotorSimple.Direction.REVERSE);
        FLmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        BLmotor.setDirection(DcMotorSimple.Direction.FORWARD);
        BRmotor.setDirection(DcMotorSimple.Direction.REVERSE);

//        releaseMotor.setDirection(DcMotorSimple.Direction.FORWARD);
//        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        waitForStart();
        ElapsedTime timer = new ElapsedTime();
        boolean running = false;

        while(opModeIsActive()){
            double rx = gamepad2.left_stick_x;
            double y = -gamepad2.left_stick_y; // Remember, Y stick value is reversed
            //double x = gamepad2.left_stick_x * 1.1; // Counteract imperfect strafing
            double x = gamepad2.right_stick_x;

            // Denominator is the largest motor power (absolute value) or 1
            // This ensures all the powers maintain the same ratio,
            // but only if at least one is out of the range [-1, 1]
//            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
//            double frontLeftPower = (y + x + rx) / denominator;
//            double backLeftPower = (y - x + rx) / denominator;
//            double frontRightPower = (y + x - rx) / denominator;
//            double backRightPower = (y - x - rx) / denominator;
            double theta = Math.atan2(y, x);
            double power = Math.hypot(x,y);

            double sin = Math.sin(theta - Math.PI/4);
            double cos = Math.cos(theta - Math.PI/4);
            double max = Math.max(Math.abs(sin), Math.abs(cos));


            double frontLeftPower = power * cos/max + rx;
            double frontRightPower = power * sin/max - rx;
            double backLeftPower = power * sin/max + rx;
            double backRightPower = power * cos/max - rx;
            FLmotor.setPower(frontLeftPower);
            FRmotor.setPower(frontRightPower);
            BRmotor.setPower(backLeftPower);
            BLmotor.setPower(backRightPower);
            if ((power + Math.abs(rx)) > 1){
                frontLeftPower   /= power + Math.abs(rx);
                frontRightPower /= power + Math.abs(rx);
                backLeftPower    /= power + Math.abs(rx);
                backRightPower  /= power + Math.abs(rx);


            boolean tf = false;
            if (gamepad2.a){
                if(tf) {
                    tf = false;


                } else if (tf == false) {
                    tf = true;
                }


            }
            if(tf){
               //releaseMotor.setPower(gamepad2.left_stick_y);

            }else{
                //releaseMotor.setPower(0);

            }


// Inside the while (opModeIsActive()) loop
                if (gamepad2.b && !running) {

                    timer.reset();
                    running = true;
                }

                if (running) {
                    double elapsed = timer.milliseconds();

                    if (elapsed >= 1500) {
                  //      s1.setPosition(0);
                  //      s2.setPosition(0);
                  //      s3.setPosition(0);
                        running = false;
                    } else if (elapsed >= 1000) {
                  //      s3.setPosition(0.4);
                    } else if (elapsed >= 500) {
                  //      s2.setPosition(0.5);
                    } else if (elapsed >=0) {
                  //      s1.setPosition(0.8);

                    }
                }

            }

        }
    }


}
