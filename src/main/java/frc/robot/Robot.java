// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;


import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;

import static edu.wpi.first.units.Units.MetersPerSecond;
import static edu.wpi.first.units.Units.RadiansPerSecond;
import static edu.wpi.first.units.Units.RotationsPerSecond;

import com.ctre.phoenix6.swerve.SwerveRequest;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine.Direction;
import frc.robot.subsystems.Climber;
import frc.robot.subsystems.Intake;
import frc.robot.subsystems.Shooter;
import frc.robot.subsystems.Swerve;
import frc.robot.util.BotConstants;
import frc.robot.util.Field;
import frc.robot.TunerConstants;
import frc.robot.commands.ZeroClimberCommand;
import frc.robot.util.Field.Alliance_Find;

public class Robot extends TimedRobot {
  private Command m_autonomousCommand;

  private final Telemetry logger;
      private double MaxSpeed = 1.0 * TunerConstants.kSpeedAt12Volts.in(MetersPerSecond)*0.7; // kSpeedAt12Volts desired top speed
    private double MaxAngularRate = RotationsPerSecond.of(0.75).in(RadiansPerSecond); // 3/4 of a rotation per second max angular velocity
   /* Setting up bindings for necessary control of the swerve drive platform */
    private final SwerveRequest.FieldCentric drive = new SwerveRequest.FieldCentric()
            .withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1) // Add a 10% deadband
            .withDriveRequestType(DriveRequestType.OpenLoopVoltage); // Use open-loop control for drive motors
    private final SwerveRequest.SwerveDriveBrake brake = new SwerveRequest.SwerveDriveBrake();
    private final SwerveRequest.PointWheelsAt point = new SwerveRequest.PointWheelsAt();


    private final CommandXboxController joystick = new CommandXboxController(0);

    private double scale(double v){
        return Math.pow(v,2)*Math.signum(v);
    }


    private void configureBindings() {
        // Note that X is defined as forward according to WPILib convention,
        // and Y is defined as to the left according to WPILib convention.
        Swerve.get().setDefaultCommand(
            // Drivetrain will execute this command periodically
            Swerve.get().applyRequest(() ->
                drive.withVelocityX(scale(-joystick.getLeftY() * MaxSpeed)) // Drive forward with negative Y (forward)
                    .withVelocityY(scale(-joystick.getLeftX() * MaxSpeed)) // Drive left with negative X (left)
                    .withRotationalRate(scale(-joystick.getRightX() * MaxAngularRate)) // Drive counterclockwise with negative X (left)
            )
        );

        // Idle while the robot is disabled. This ensures the configured
        // neutral mode is applied to the drive motors while disabled.
        final var idle = new SwerveRequest.Idle();
        RobotModeTriggers.disabled().whileTrue(
            Swerve.get().applyRequest(() -> idle).ignoringDisable(true)
        );

        joystick.a().whileTrue(Swerve.get().applyRequest(() -> brake));
        joystick.b().whileTrue(Swerve.get().applyRequest(() ->
            point.withModuleDirection(new Rotation2d(-joystick.getLeftY(), -joystick.getLeftX()))
        ));
        joystick.x().whileTrue(new ZeroClimberCommand(Climber.get()));
        joystick.y().whileTrue(Climber.get().doExtend());


        Swerve.get().registerTelemetry(logger::telemeterize);
    }
  public Robot() {
    this.logger = new Telemetry(5);
    //Binds.DriverStation2026.bind();
    Alliance_Find alliance_finder = new Alliance_Find();
    configureBindings();
    //Binds.Controller.bind();
    Auto.initialize(
            new Auto.NamedCommand("Shoot", Shooter.get().Shoot(
        BotConstants.Shooter.velocityTable.get(DistanceFinder(Field.Alliance_Find.hub)),
        BotConstants.Hood.shooterTable.get(DistanceFinder(Field.Alliance_Find.hub)))),
           new Auto.NamedCommand("Intake", Intake.get().doIntake()),
               new Auto.NamedCommand("Reset Intake", Intake.get().doStow())

    );
    /*Auto.initialize(
    new Auto.NamedCommand("Shoot", Shooter.get().Shoot(
        BotConstants.Shooter.velocityTable.get(DistanceFinder(Field.Alliance_Find.hub)),
        BotConstants.Hood.shooterTable.get(DistanceFinder(Field.Alliance_Find.hub)))),
    
    new Auto.NamedCommand("Pass_1", Shooter.get().Shoot(
        BotConstants.Shooter.velocityTable.get(DistanceFinder(Field.Alliance_Find.Pass_1)),
        BotConstants.Hood.shooterTable.get(DistanceFinder(Field.Alliance_Find.Pass_1)))),
    
    new Auto.NamedCommand("Pass_2", Shooter.get().Shoot(
        BotConstants.Shooter.velocityTable.get(DistanceFinder(Field.Alliance_Find.Pass_2)),
        BotConstants.Hood.shooterTable.get(DistanceFinder(Field.Alliance_Find.Pass_2)))),

    new Auto.NamedCommand("Intake", Intake.get().doIntake()),
    
    new Auto.NamedCommand("Reset Intake", Intake.get().doStow()),

    new Auto.NamedCommand("Climb L1", Climber.get().climbL1())
);*/
    
    
    
  }

public double DistanceFinder(Translation2d targetPosition){
    return Swerve.get().getPose().getTranslation().getDistance(targetPosition);
  }

  @Override
  public void robotPeriodic() {
    logger.telemeterize(Swerve.get().getState());
    CommandScheduler.getInstance().run();
  }

  @Override
  public void disabledInit() {}

  @Override
  public void disabledPeriodic() {}

  @Override
  public void disabledExit() {}

@Override
	public void autonomousInit() {
		m_autonomousCommand = Auto.getSelectedAuto();

		if (m_autonomousCommand != null) {
			CommandScheduler.getInstance().schedule(m_autonomousCommand);
		}
	}



  @Override
  public void autonomousPeriodic() {}

  @Override
  public void autonomousExit() {}

  @Override
  public void teleopInit() {
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }
  }

  @Override
  public void teleopPeriodic() {}

  @Override
  public void teleopExit() {}

  @Override
  public void testInit() {
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {}

  @Override
  public void testExit() {}
}
