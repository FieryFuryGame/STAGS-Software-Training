# Module 02 - Robot-Code Structure
We're getting past the introductory stuff in just a moment! It is important that you understand the purpose of the different files and directories in these projects. We use command-based programming, so this will be different from some other robot projects. You may notice a ``finished`` folder for this project. Please avoid checking this folder until the end of this lesson.

Like any Java project, all code is located inside the **src\\main\\** directory. There are two directories here, **java\\** and **deploy\\**. 

## Java Directory

Actual Java code is located inside the java\\ directory.
There are three main code files to pay attention to.

### Robot.java

This is the **starting point** for any robot code. It has a couple of major functions.

1. Initialize the rest of the robot code (including RobotContainer.java). (It's the starting point!)

2. Run certain event driven processes.

In Robot.java, there are functions that will run on mode changes, or while a mode is set. Here are a few, though there are functions for every mode the robot could be in.

```java
    @Override
    public void teleopInit() {
        if (m_autonomousCommand != null) {
            CommandScheduler.getInstance().cancel(m_autonomousCommand);
        }
    }

    @Override
    public void robotPeriodic() {
        m_timeAndJoystickReplay.update();
        CommandScheduler.getInstance().run();
        ...
    }

    @Override
    public void autonomousExit() {}
```

``teleopInit()`` is triggered every time that the teleop mode is enabled. In this project, it will stop the autonomous command, which might still be driving otherwise.

``robotPeriodic()`` will run every 20 milliseconds (50 times per second) while the robot is on. This is regardless of if the robot is enabled or disabled. Here, it is doing two things. First, it logs any information it can from the robot to be viewed later (this is a function of the swerve template). Then, much more importantly, it runs the CommandScheduler. The Command Scheduler is, according to the WPILib documentation:

> responsible for actually running commands. Each iteration (ordinarily once per 20ms), the scheduler polls all registered buttons, schedules commands for execution accordingly, runs the command bodies of all scheduled commands, and ends those commands that have finished or are interrupted.<sup>1</sup>

We will go over this in more detail later. (This is probably the most important thing that Robot.java does)

``autonomousExit()`` doesn't do anything at the moment, but would run on disabling the robot while it is in the teleoperated mode.

We won't write a ton of code in Robot.java, generally, though it is very good to know about.

### RobotContainer.java
RobotContainer is responsible for coordinating everything, in loose terms. This is where button bindings are set and where subsystems (subsystems being the controlled classes on a robot) are initialized. This is again a point where a lot of things will make more sense later on.

```java
public final ExampleSubsystem example = new ExampleSubsystem(); // Subsystem initialization

private final CommandXboxController joystick = new CommandXboxController(0); // Controller initialization

// Button Bindings
private void configureBindings() {
    drivetrain.setDefaultCommand(
        drivetrain.applyRequest(() ->
            drive.withVelocityX(-joystick.getLeftY() * MaxSpeed)
                .withVelocityY(-joystick.getLeftX() * MaxSpeed)
                .withRotationalRate(-joystick.getRightX() * MaxAngularRate)
        )
    );

    joystick.a().whileTrue(drivetrain.applyRequest(() -> brake));
}
```

### Constants.java
Constants isn't nearly as vital to the control flow, but is important for organization. It holds information like motor IDs, field information, and other values that may be used in multiple areas. The information is organized in static classes that are accessible from anywhere. Every value is also final (constant!), so that these values are protected from unintentional changes.

Here's an excerpt from Constants on our 2026 robot code, ``FieldConstants``:

```java
public static final class FieldConstants {
    public static final Pose2d blueHubCenter = new Pose2d(4.625, 4.025, Rotation2d.kZero);
    public static final Pose2d redHubCenter = new Pose2d(11.925, 4.025, Rotation2d.kZero);

    public static final Pose2d blueLeft = new Pose2d(2.085, 6.111, Rotation2d.kZero);
    public static final Pose2d blueRight = new Pose2d(2.085, 2.035, Rotation2d.kZero);
    public static final Pose2d redLeft = new Pose2d(14.51, 2.035, Rotation2d.kZero);
    public static final Pose2d redRight = new Pose2d(14.51, 6.111, Rotation2d.kZero);
}
```

## Subsystems

Subsystems are the major components of the robot. For example, on our robot for 2026, we had a shooter, intake, and indexer. This template already has a drivetrain! We'll discuss commands soon, which will help you understand subsystems more clearly. For now, it's important to know that motors are controlled inside of subsystems, and that commands scheduled are usually here.

A subsystem will extend ``SubsystemBase`` upon creation. The subsystem will also have a constructor for initialization. This is where motors would be configured and zeroed (assume the motor is at a known position and set the starting position to this)
```java
public class ExampleSubsystem extends SubsystemBase {

    public IntakeSubsystem() {
        // Configure motors here
    }
    ... // Control code below
}
```

Subsystems also have their own periodic function from SubsystemBase. Like the periodic methods in Robot.java, these run every 20 milliseconds. We typically use this method for logging values, and any logic that needs to be updated as the robot runs, but isn't necessarily a control either.

```java
    @Override
    public void periodic() {
        // Logging!
    }
```

## Lesson Completion
**Files that should be modified:** Constants.java, IntakeSubsystem.java, RobotContainer.java
1. In Constants.java, create a new class called CANConstants. This class will hold our motor IDs. Create two integer variables, ``intakeRollerMotorID`` and ``intakeDeployMotorID``, with the values 9 and 10, respectively.

2. Locate the ``IntakeSubsystem.java`` class. Make it extend SubsystemBase, and give it a constructor. For now, make the subsystem print "Configuring Motors..." to console when initialized. We will replace this in a later module.

3. Use the autofill in VSCodium to add a periodic() method. Just begin typing the word periodic, and then press tab when you see it as an option. We will add to this periodic method in the next module.

4. In ``RobotContainer.java``, initialize ``IntakeSubsystem`` underneath the drivetrain initialization.

5. Start simulation and check that the console prints your message from the intake subsystem.

### Footnotes
1. [Command Scheduler explanation from: https://docs.wpilib.org/en/stable/docs/software/commandbased/command-scheduler.html](https://docs.wpilib.org/en/stable/docs/software/commandbased/command-scheduler.html)