package org.firstinspires.ftc.teamcode.OpMode.TeleOp;


import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.OpMode.TeleOp.SubSystem.Constant;
import org.firstinspires.ftc.teamcode.OpMode.TeleOp.SubSystem.MecanumDrive;
import org.firstinspires.ftc.teamcode.OpMode.TeleOp.SubSystem.Shooter;
import org.firstinspires.ftc.teamcode.OpMode.TeleOp.SubSystem.Spindexer;

@TeleOp(name = "RED TeleOp")
public class RedTeleOp extends OpMode {

    private MecanumDrive drive;
    private Shooter shooter;
    private Spindexer spindexer;
    private boolean FieldCentric = false;
    private boolean prevRB1, prevY2, prevA = false;

    @Override
    public void init() {
        drive = new MecanumDrive(hardwareMap);
        shooter = new Shooter(hardwareMap);
        spindexer = new Spindexer(hardwareMap);
    }

    @Override
    public void loop() {
        // 1. DRIVE
        drive.pinpoint.update();
        drive.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x, FieldCentric);
        if (gamepad1.a && !prevA) {
            FieldCentric = !FieldCentric;
        }
        if (gamepad1.x) {
            drive.pinpoint.recalibrateIMU();
            drive.pinpoint.resetPosAndIMU();
        }
        prevA = gamepad1.a;

        // 2. VISION & AIMING
        double dist = drive.distanceToGoal(Constant.GOAL_CENTER_X, Constant.RED_GOAL_CENTER_Y);
        double rawTurretAngle = drive.getAngleToGoal(Constant.GOAL_CENTER_X, Constant.RED_GOAL_CENTER_Y);
        shooter.updateShootingParams(dist,20);
        shooter.updateTurret(rawTurretAngle);

        // 3. INTAKE CONTROL
        if (gamepad1.right_bumper && !prevRB1) {
            if (spindexer.intakeStage == -1) spindexer.startIntake();
            else spindexer.stopIntake();
        }
        prevRB1 = gamepad1.right_bumper;

        // 4. OUTTAKE CONTROL
        if (gamepad2.y && !prevY2) {
            if (spindexer.outtakeStage == -1) spindexer.startOuttake();
            else spindexer.stopOuttake();
        }
        prevY2 = gamepad2.y;

        // 5. SUBSYSTEM UPDATES
        shooter.runShooter(spindexer.outtakeStage != -1);
        spindexer.update(gamepad2.left_bumper, shooter.isReady());

        // 6. TELEMETRY
        telemetry.addData("Artifacts", spindexer.artifacts.size());
        telemetry.addData("Shooter Velo", shooter.leftShooter.getVelocity());
        telemetry.addData("Distance (ll)", "%.2f", shooter.limelightDistanceInch);
        telemetry.addData("Distance (odo)", "%.2f", drive.distanceToGoal(Constant.GOAL_CENTER_X, Constant.RED_GOAL_CENTER_Y));
        telemetry.update();
    }
}