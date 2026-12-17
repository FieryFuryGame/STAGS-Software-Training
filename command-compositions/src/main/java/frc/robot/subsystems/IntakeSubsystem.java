package frc.robot.subsystems;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;

import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants.CANConstants;

public class IntakeSubsystem extends SubsystemBase {

    TalonFX roller = new TalonFX(CANConstants.intakeRollerMotorID, new CANBus("omega"));
    TalonFX deploy = new TalonFX(CANConstants.intakeDeployMotorID, new CANBus("omega"));

    VelocityVoltage velocityControl = new VelocityVoltage(0).withSlot(0);
    MotionMagicVoltage positionControl = new MotionMagicVoltage(0).withSlot(0);

    public Trigger runRollerTrigger = new Trigger(() -> roller.getPosition().getValueAsDouble() > 14);
    
    public IntakeSubsystem() {
        MotorOutputConfigs deployOutputConfigs = new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive).withNeutralMode(NeutralModeValue.Brake);
        MotorOutputConfigs rollerOutputConfigs = new MotorOutputConfigs().withNeutralMode(NeutralModeValue.Coast);

        MotionMagicConfigs deployMotionMagicConfigs = new MotionMagicConfigs();
        deployMotionMagicConfigs.MotionMagicCruiseVelocity = 80;
        deployMotionMagicConfigs.MotionMagicAcceleration = 200;
        deployMotionMagicConfigs.MotionMagicJerk = 1000;

        Slot0Configs slot0Configs = new Slot0Configs()
            .withKP(.2)
            .withKI(0)
            .withKD(.124)
            .withKV(5)
            .withKA(10);
        
        roller.getConfigurator().apply(rollerOutputConfigs);
        roller.getConfigurator().apply(slot0Configs);
        deploy.getConfigurator().apply(deployOutputConfigs);
        deploy.getConfigurator().apply(deployMotionMagicConfigs);
        deploy.getConfigurator().apply(slot0Configs);

        runRollerTrigger.onTrue(intake()).onFalse(stopIntake());
    }

    public void moveDeploy(double position) {
        deploy.setControl(positionControl.withPosition(position));
        System.out.println("Moving deploy to " + position);
    }

    public void runRoller(double velocity) {
        roller.setControl(velocityControl.withVelocity(velocity));
        System.out.println("Running roller at speed of " + velocity);
    }

    public Command deployIntake() {
        return runOnce(() -> moveDeploy(15));
    }

    public Command retractIntake() {
        return runOnce(() -> moveDeploy(0));
    }

    public Command intake() {
        return runOnce(() -> runRoller(75));
    }

    public Command stopIntake() {
        return runOnce(() -> runRoller(0));
    }

    @Override
    public void periodic() {
        SmartDashboard.putNumber("Deploy Position", deploy.getPosition().getValueAsDouble());
        SmartDashboard.putNumber("Deploy Velocity", deploy.getVelocity().getValueAsDouble());
        SmartDashboard.putNumber("Roller Position", roller.getPosition().getValueAsDouble());
        SmartDashboard.putNumber("Roller Velocity", roller.getVelocity().getValueAsDouble());
    }
}
