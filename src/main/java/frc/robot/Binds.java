package frc.robot;

import static edu.wpi.first.units.Units.MetersPerSecond;

import java.util.Optional;

import com.ctre.phoenix6.swerve.SwerveRequest;
import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import frc.robot.commands.AutoAlign;
import frc.robot.subsystems.Intake;
import frc.robot.subsystems.Shooter;
import frc.robot.subsystems.Swerve;
import frc.robot.subsystems.Intake.Pivot;
import frc.robot.util.*;

public class Binds {

	public static Optional<Alliance> alliance = DriverStation.getAlliance();
	public static Translation2d hub = Field.Alliance_Find.hub;
	public static Translation2d Pass_1 = Field.Alliance_Find.Pass_1;
	public static Translation2d Pass_2 = Field.Alliance_Find.Pass_2;
	private static double MaxSpeed=TunerConstants.kSpeedAt12Volts.in(MetersPerSecond);
			//Standard driving
	private static final SwerveRequest.FieldCentric swerveFCDriveRequest = 
		new SwerveRequest.FieldCentric()
		.withDeadband(TunerConstants.kSpeedAt12Volts.in(MetersPerSecond) * 0.05)
		.withRotationalDeadband(/*TunerConstants.MaxAngularRate **/ 0.05)
		.withDriveRequestType(DriveRequestType.OpenLoopVoltage);
	
    /* Setting up bindings for necessary control of the swerve drive platform */
    private static final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
            .withDeadband(5 * 0.1).withRotationalDeadband(3 * 0.1) // Add a 10% deadband
            .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors
			
		
			
public static final class DriverStation2026 {
	static {
		DriverStation.silenceJoystickConnectionWarning(true);
		}
			
			
	public static final void bind() {
					// Map Joysticks
		Swerve.get().setDefaultCommand(Swerve.get().applyRequest(
			() -> swerveFCDriveRequest.withVelocityX(Math.pow(HumanControls.DriverPanel.leftJoyY.getAsDouble(), 2))
				.withVelocityY(Math.pow(HumanControls.DriverPanel.leftJoyX.getAsDouble(), 2))
				.withRotationalRate(Math.pow(HumanControls.DriverPanel.rightJoyX.getAsDouble(), 2))));
			
			// Reset Gyro
			HumanControls.DriverPanel.resetGyro.onTrue(new InstantCommand(() -> Swerve.get().seedFieldCentric()));
		}
	}
			
			
			
public static final class Controller {
	static {
		DriverStation.silenceJoystickConnectionWarning(true);
		}
	
	//Xbox controller methods, simplifies and cleans up the bind() method a lot
	private static double getDriveForward() {
		return Math.pow(HumanControls.SingleXboxController.leftJoyY.getAsDouble(), 2) * Math.signum(HumanControls.SingleXboxController.leftJoyY.getAsDouble());
	}
	
	private static double getDriveRight() {
		return Math.pow(HumanControls.SingleXboxController.leftJoyX.getAsDouble(), 2) * Math.signum(HumanControls.SingleXboxController.leftJoyX.getAsDouble());
	}
	private static double getRotationClockwise() {
		return Math.pow(HumanControls.SingleXboxController.rightJoyX.getAsDouble(), 2) * Math.signum(HumanControls.SingleXboxController.rightJoyX.getAsDouble());
	}	
			
	public static final void bind() {
		/*Swerve.get().setDefaultCommand(Swerve.get().applyRequest(
			() -> swerveFCDriveRequest
			.withVelocityX(getDriveForward()*MaxSpeed)
			.withVelocityY(getDriveRight()*MaxSpeed)
			.withRotationalRate(getRotationClockwise()*3))); //Standard driving*/
		         Swerve.get().setDefaultCommand(
            // Drivetrain will execute this command periodically
            Swerve.get().applyRequest(() ->
                Binds.drive.withVelocityX(-HumanControls.SingleXboxController.leftJoyY.getAsDouble()*MaxSpeed) // Drive forward with negative Y (forward)
                    .withVelocityY(-HumanControls.SingleXboxController.leftJoyX.getAsDouble()*MaxSpeed) // Drive left with negative X (left)
                    .withRotationalRate(HumanControls.SingleXboxController.rightJoyX.getAsDouble()*MaxSpeed) // Drive counterclockwise with negative X (left)
            ));
        

	HumanControls.SingleXboxController.X.whileTrue(new AutoAlign(hub)); //Auto align and rev
	HumanControls.SingleXboxController.Y.and(HumanControls.SingleXboxController.LB).whileTrue(new AutoAlign(Pass_1)); //Auto Align to conrer
	HumanControls.SingleXboxController.Y.and(HumanControls.SingleXboxController.RB).whileTrue(new AutoAlign(Pass_2));//Auto Align to the corner again
	HumanControls.SingleXboxController.LT.whileTrue(Intake.get().doIntake()); //Intake

	HumanControls.SingleXboxController.LT.onFalse(Intake.get().doStow()); //Stow when the LT button is not pressed
	HumanControls.SingleXboxController.RT.whileTrue(Shooter.get().intake_shooter()); //Feed the balls from the hopper into the intake
	//HumanControls.SingleXboxController.A.whileTrue(Swerve.get().alignToClimb()); //PathFind to the climb
				
		}
	}
}
