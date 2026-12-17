# Module 04 - Commands and Triggers
Now, we can finally begin linking our intake controls to buttons. At the end of this module, the "robot" will be functionally working, though we will do a lot to make it "competition ready" over the rest of the course.

First, we need to introduce commands. I've referenced them in a few places, but I haven't actually explained what they are or look like. Commands are basically any action the robot can take. They are composed of three components: executable code, a subsystem requirement (though this isn't always necessary), and an end condition. We will discuss these here.

## Creating Commands
WPILib provides multiple helpful factory functions to create commands. The ones that we will use are ``runOnce()`` and ``run()``

**``runOnce()``** creates a command that calls a function or block of code once (inside of a lambda), and then finishes. To run multiple statements in one runOnce() command, you can use **{}** brackets. Assume that the examples below are run inside of a subsystem.

**Example**:
```java
public Command exampleCommand() {
    return this.runOnce(() -> doThings());
}

public Command exampleCommand() {
    return this.runOnce(() -> {
        int x = 2;
        doThingOne(x);
        doThingTwo();
    });
}
```

By creating the command inside of the subsystem, you are automatically setting that subsystem as a requirement of the command. What this means for a command is that another command that runs while the command is running could disable it. This means that a subsystem can't run two commands at once. If you want to add more subsystem requirements (or have created a command using the Commands class, which will not require subsystems automatically), then they can be added as a second argument.

**``run()``** creates a command that will run repeatedly until either interrupted or finished by an end condition. If neither of these things happen, then the command could run forever.

**Example**:

```java
public Command exampleCommand() {
    // This command will run until interrupted.
    return this.run(() -> doThings());
}
```

### End Conditions
There are certain "decorators" that can be added to a command to change it's behavior. We will talk about two of these here. The **``until()``** decorator is used to set a condition that will end the command if true. For example, we could check if a motor is rotated beyond a specific position.

**Example**:
```java
public Command exampleCommand() {
    // This command will end when interrupted or when the condition is true.
    return this.run(() -> doThings()).until(() -> motor.getPosition().getValueAsDouble() > 45.0);
}
```

The **``withTimeout()``** decorator will cause the command to end after a specified number of seconds.
**Example**:
```java
public Command exampleCommand() {
    // This command will end after 5 seconds running.
    return this.run(() -> doThings()).withTimeout(5);
}
```

Now you know how to create commands, lets learn how to run them!

## Triggers
**Triggers** are booleans that will schedule commands depending on their value. Controller buttons are a type of trigger, though you can also create your own triggers. There are four ways that a trigger can schedule a command: ``onTrue()``, ``onFalse()``, ``whileTrue()``, and ``whileFalse()``.

### Accessing triggers from a controller
On an Xbox Controller (``CommandXboxController``), triggers are the name of the button.

**Example**:
```java
// The A button on the Xbox Controller.
controller.a().onTrue(exampleCommand());
// The left trigger on the Xbox Controller.
controller.leftTrigger().onFalse(exampleCommand());
// The D-pad up button on the Xbox Controller.
controller.povUp().whileTrue(exampleCommand());
```

### Creating custom triggers
Sometimes you want triggers that aren't related to a controller. You can create a trigger like this (usually inside of a subsystem):

**Example**:
```java
public Trigger exampleTrigger = new Trigger(() -> motor.getPosition() > 45.0);
```
You can also compose a trigger from multiple triggers using ``and()`` or ``or()``. For example:

**Example**:
```java
// Will require both triggers to fit a condition.
controller.x().and(exampleTrigger);
// Will require one of these to fit a condition.
controller.povLeft().or(exampleTrigger);
```

### onTrue() and onFalse()
Using ``onTrue()`` or ``onFalse()`` will run a command only the moment that a trigger becomes true or false. Note that they do not change the rules of the command itself. A command created using ``run()`` will repeat indefinitely until interrupted or ended, even if the trigger condition changes.

**Example**:
```java
// exampleCommand() will run when the X button is first pressed.
controller.x().onTrue(exampleCommand());
// exampleCommand() will run when the left bumper is first let go of.
controller.leftBumper().onFalse(exampleCommand());
```

### whileTrue() and whileFalse()
Using ``whileTrue()`` or ``whileFalse()`` will run a command when a trigger becomes true or false. These will also cancel/interrupt the command when the trigger changes again. If a command finishes or is interrupted, not because of the trigger, it will not be run again.

**Example**:
```java
// exampleCommand() will run when the down button is first pressed, and will be stopped when the button stops being pressed.
controller.povDown().whileTrue(exampleCommand());
// exampleCommand() will run when the back button is let go of, and will be stopped when the back button is pressed again.
controller.back().whileFalse(exampleCommand());
```
## Lesson Completion
**Files that should be modified:** IntakeSubsystem.java, RobotContainer.java

For this intake, let's assume that the intake roller should always be running if it is deployed (this allows me to showcase triggers much more easily).

1. Move to **IntakeSubsystem.java**. Start by creating a ``runOnce()`` command named ``deployIntake()`` that will move the deploy motor to 15 rotations. Use the ``moveDeploy()`` function you created previously.

2. Create another named ``retractIntake()`` that will move the deploy motor back to 0 rotations.

3. Move to ``RobotContainer.java``. Inside of ``configureBindings()``, set the left trigger to deploy the intake, and the right trigger to retract the intake.

4. Return to ``IntakeSubsystem.java``. Create a trigger named ``runRollerTrigger``, that will be true when the deploy motor has a position greater than 14 (We can't have it be 15 exactly, since the motor may undershoot very slightly).

5. Create a command to run the roller motor at 75rps, along with one to run the motor at 0rps.

6. At the bottom of the constructor for the subsystem, set ``runRollerTrigger`` to run the roller motor when the condition is true, and stop the roller motor when the condition is false.

7. Run the sim and test! Because this is a simulated environment, the roller trigger sadly won't work, but every other piece will.
