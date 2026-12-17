# Module 05 - Command Compositions
We quickly touched on command decorators previously when talking about the ``until()`` and ``withTimeout()`` decorators. There are multiple others that are useful to know. In this module, we will also discuss the different kinds of command groups.

## Repeating Commands
Decorating a command with ``repeatedly()`` will cause it to repeat everytime that it finishes, up until it is interrupted.

**Example**:
```java
exampleCommand().repeatedly();
```

## Running When Disabled
By decorating a command with ``ignoringDisable(boolean doesRunWhenDisabled)``, you can allow a command to run without the robot being enabled. By default, on all commands, this value is false. Even if a command begins running during an enable, disabling will interrupt the command. Note that this won't allow motors or mechanisms on the robot to move while disabled (this is a safety feature built into the motor firmware, so there's no bypassing it).

**Example**:
```java
exampleCommand().runsWhenDisabled(true);
```

## Conditional Commands
There are instances where you do not want a command to run in a certain state. The ``unless()`` decorator creates a command that will only run if a condition is false. This is written similarly to an ``until()`` decorator. ``onlyIf()`` is the inverse of this.

**Example**:
```java
// Only run if the motor position is 14 or higher.
exampleCommand().unless(() -> motor.getPosition().getValueAsDouble() < 14);
```

## Command Exits
Sometimes, it may be useful to perform an action when a command ends without running that command on every repeat. ``finallyDo()`` will cause a command to run a function on finish or interrupt. ``handleInterrupt()`` will only run a function when a command has been interrupted.

**Example**:
```java
// exitFunction is not a command, just to be clear.
this.run(() -> doThing()).finallyDo(exitFunction());
```

## Changing Interruption Behavior
You can change how a command behaves when interrupted. If you want a specific command to persist over another, you can tell it to instead cancel the interrupting command. Do this using the ``withInterruptionBehavior()`` decorator.

**Example**:
```java
// The default. Cancel the interrupted command.
exampleCommand().withInterruptionBehavior(InterruptionBehavior.kCancelSelf);

// Cancel the interrupting command.
exampleCommand().withInterruptionBehavior(InterruptionBehavior.kCancelIncoming);
```

## Sequencing Commands
Commands can also be sequenced one after another using the ``andThen()`` decorator. This is called a SequentialCommandGroup. When one command ends, the next will start immediately after.

**Example**:
```java
// 1, then 2, then 3, then 4.
commandOne().andThen(commandTwo(), commandThree(), commandFour())
```

It is important to note that if a command has a subsystem requirement, then that requirement will be added to all of them. Any command running from any of those subsystems will cancel the entire group. Also, ``ignoringDisable()`` will only work if all of them have that decorator as true. Otherwise, the command will act as though it is false.

## Running Commands in Parallel
You can also run multiple commands in a group at the same time, in parallel. The important thing here is that two commands inside a parallel group shouldn't be from the same subsystem, as they would just interrupt each other. This is something that is checked for when the code is being built, and will throw an error if it is caught.

There are three types of parallel command groups. A basic parallel command group, a deadline parallel command group, and a race parallel command group.

### Basic Parallel Command Groups
To create a basic parallel command group, you can use the ``alongWith()`` decorator. Both commands will run at the exact same time without any impact on each other.

**Example**:
```java
commandOne().alongWith(commandTwo());
```

### Deadline Parallel Command Group
In a deadline parallel command group, the original command acts as a deadline for the others. When the original command finishes, any other commands in the group will be interrupted. To create this kind of group, use the ``deadlineFor()`` decorator.

**Example**:
```java
// When commandOne() finishes, the other two commands will stop.
commandOne().deadlineFor(commandTwo(), commandThree());
```

### Race Parallel Command Group
In a race parallel command group, any command finishing will interrupt the others in the group. You can create this kind of group using the ``raceWith()`` decorator.

**Example**:
```java
// If one of these commands finishes, the others will stop.
commandOne().raceWith(commandTwo(), commandThree());
```

## Wait Commands
I very quickly want to cover wait commands, which are incredibly useful for sequencing. They don't perform an action, but will stall a command group for a certain amount of time, or until a condition is true. You can create one that waits a number of seconds by using the factory function ``Commands.waitSeconds()``.

**Example**:
```java
commandOne().andThen(Commands.waitSeconds(5.0), commandTwo())
```

If you want to wait until a condition is true, you can use ``Commands.waitUntil()``.

**Example**:
```java
commandOne().andThen(Commands.waitUntil(() -> motor.getVelocity().getValueAsDouble() > 50.0), commandTwo());
```

## Lesson Completion
**Files that should be modified:** RobotContainer.java

For this lesson, we are going to create a command that moves the intake in, and then back out almost immediately after. Pressing this multiple times will hopefully move game pieces more easily through the rest of the robot.

1. Open ``RobotContainer.java``. You will create a button binding on the Y button. The command will trigger when the button is first pressed, and will be a sequential command group. Here are the commands.

- A command that will move the intake in.
- A command that waits half a second.
- A command that moves the intake back out.

2. We have a potential issue now. The trigger we created to run the intake roller is now able to very easily interrupt this command. Change the interruption behavior of the commands in the group to cancel any incoming commands.

3. Run the sim and test!