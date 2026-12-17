# Module 03 - Motor Control
We're now at the point where we can begin adding actual control code to our robot. Of course, we need motors! We use Kraken x60s and Kraken x44s. In code, these are referred to as ``TalonFX`` motors, because this is the firmware they run. You can initialize a TalonFX motor like this:

```java
TalonFX motor = new TalonFX(11, new CANBus("rio"));
```

The first argument is the Motor ID. Motor IDs are set in a separate software, and correspond to each motor. The second argument is the name of the CAN bus that the motor is on. In 2027, we will have five different CAN buses, which can each have their own motors with different motor IDs.

## Configuring Motors
Each motor has various settings that will change it's behavior. Configuring should happen in the constructor of a subsystem. The configuration is held inside an object called ``TalonFXConfiguration``. Different configuration types can be added and changed on this base object.

### Motor Output
There are two options that we will go over here:

1. Motor Inverting

By default, TalonFX motors will spin forward in the counter-clockwise direction. By inverting them, you can make them spin forward clockwise.

```java
MotorOutputConfigs motorOutputDefault = new MotorOutputConfigs().withInverted(InvertedValue.CounterClockwise_Positive) // This motor config is not inverted

MotorOutputConfigs motorOutputInverted = new MotorOutputConfigs().withInverted(InvertedValue.Clockwise_Positive) // This motor config is inverted
```

2. Neutral Modes

When a motor isn't moving, should it resist motion from other sources (say, a robot pushing a mechanism that is stopped)? This is what the Neutral Mode controls. If the motor shaft is supposed to be easily rotated, then the motor should be in Coast mode. If the motor shaft should resist motion, then the motor is in Brake mode.

```java
MotorOutputConfigs motorOutput = new MotorOutputConfigs().withNeutralMode(NeutralModeValue.Brake);
```

### Current Limits
Current limiting keeps one motor from drawing too much power. This will be what prevents brownouts, or even shutdowns, from occuring. Making sure that every motor only uses the amount of power that it needs is extremely important for any competitive robot.

Through logging the current draw (in amps) that each motor is using, we can see how much a motor needs to be allowed. For example, in 2026. The feeder on our robot was drawing a very unnecessary amount of current (probably around 40A, with spikes closer to 60A). We configured the motor to only use around 20A, which worked fine.

Here's what this configuration looks like:

```java
CurrentLimitConfigs currentLimits = new CurrentLimitConfigs().withSupplyCurrentLimit(20).withSupplyCurrentLimitEnable(true); // The motor with this configuration will be limited to 20 amps.
```

### Motor Slots and PID Tuning
Each motor has different configuration slots for PID (Proportional, Integral, Derivative) values. These control how the motor moves for specific requests, typically when targeting a speed or position. Tuning these values precisely allows a robot to run efficiently and effectively.

Taking from the YAGSL documentation, this is what those values mean generally:

> - **P:** If you're not where you want to be, get there.
> - **I:** If you haven't been where you want to be for a long time, get there faster.
> - **D:** If you're getting close to where you want to be, slow down.(1)

Each slot has a few extra values, being V (Velocity), A (Acceleration), S (Static Friction), and G (Gravity). These will have different impacts depending on the type of control (which is why we have multiple slots).

Here's a basic configuration from our shooter:

```java
Slot0Configs slot0 = new Slot0Configs()
    .withKP(0.1)
    .withKI(0)
    .withKD(0)
    .withKV(0.124);
```

### Applying Configurations
Now to apply my configurations. I can use the function ``getConfigurator().apply()`` to apply each one.

```java
motor.getConfigurator()
    .apply(motorOutputInverted)
    .apply(currentLimits)
    .apply(slot0);
```

Now we are ready to begin controlling our motors!

## Control Requests
TalonFX controls the motor with control requests. Each control request has a different function, and there are quite a lot of them. They have basically two functions, being either to run a motor at a constant speed, or to get a motor to a position and then hold that position. There is also an extra that we will talk about. We will start with speed control.

### Speed Control
With the two speed controls, we are telling the motor to move continuously until we tell it to stop.

1. **VoltageOut**: A simple request that will attempt to run the motor at a voltage from -12V to 12V. You can use the request, or the ``setVoltage()`` function that the motor has.

**Example:**
```java
// With request object
VoltageOut voltage = new VoltageOut(0.0);
motor.setControl(voltage.withOutput(12.0));

// Without request object
motor.setVoltage(12.0);
```
The main loss with this method is consistency in how fast the motor will move. Even though the motor is reaching a specific voltage, it may not be reaching the current it requires, and therefore may move slower at times. This won't be impactful in every case, though.

2. **VelocityVoltage**: Instead of voltage, VelocityVoltage takes rotations per second. This is also the first request that slot configurations will be used, to control acceleration. The output is consistent in how fast the motor will move, but not in how much current or voltage is used (since this is kind of situational). If possible, we want to be using VelocityVoltage for moving at a consistent speed. 100rps will be the maximum for a Kraken x60.

**Example:**
```java
VelocityVoltage velocity = new VelocityVoltage(0.0).withSlot(0); // Slot configuration
motor.setControl(velocity.withVelocity(-75.0)); // 75rps is 4500rpm
```

### Position Control
With these position controls, we are telling the motor to move to a specific number of rotations and then stop. This does mean that we want to know where the motor believes it is initially. A great way to do this is by putting the mechanism at a known position (for example, an elevator at it's lowest height), and then telling the motor that position is zero. On subsystem initialization, we would run this function:
```java
motor.setPosition(0.0);
```
Okay, here are the control requests.

1. **PositionVoltage**: Here, instead of specifying speed, we are specifying a number of rotations that the motor should be at. The slot configuration will be used to adjust velocity and acceleration in this case.

```java
PositionVoltage position = new PositionVoltage(0.0).withSlot(0);
motor.setControl(position.withPosition(62.85));
```

2. **MotionMagicVoltage**: Motion Magic is a type of motion profiling for TalonFX motors. It works very similarly to PositionVoltage in code, except that you can specify a Cruise Velocity (Maximum Velocity in rps), Acceleration (rps/s), and Jerk (smooths motion by fighting acceleration, optional). Where PositionVoltage races to the end position, MotionMagicVoltage results in a very smooth and consistent path to the end position, making it really good for mechanisms like elevators.(2)

```java
MotionMagicConfigs mmConfig = new MotionMagicConfigs();
motionMagicConfigs.MotionMagicCruiseVelocity = 80;
motionMagicConfigs.MotionMagicAcceleration = 160;
motionMagicConfigs.MotionMagicJerk = 1600;

motor.getConfigurator().apply(mmConfig);

MotionMagicVoltage motionMagic = new MotionMagicVoltage(0.0).withSlot(0.0);
motor.setControl(motionMagic.withPosition(-71.24));
```

### Follower Motors
If I want two motors to run in sync, then the easiest way to do this is with a follower control. The follower control turns the motor into a follower. It has a leader that it will listen for the requests of from the CAN bus. If the leader gets a request, the follower will act like it has received one, and also perform the action. Because both are seeing the request at the same time, the motors will work perfectly in sync. The follower is also able to go the opposite direction of the owner, if that is necessary.

```java
TalonFX leader = new TalonFX(9, new CANBus("rio"));
TalonFX follower = new TalonFX(10, new CANBus("rio"));

Follower followerControl = new Follower(9, MotorAlignmentValue.Opposed);
follower.setControl(followerControl); // This follower will run the opposite direction from the leader.
```

## SmartDashboard
It's important as a programmer to understand what the robot is trying to do. Being able to see motor speed and position helps. SmartDashboard is a way to send this information. In AdvantageScope, the values would appear in the left sidebar in the SmartDashboard path. Note: In 2027, SmartDashboard will be replaced with the Telemetry API. Then, you will be able to type ``Telemetry.log("name", value);``(3)

```java
SmartDashboard.putNumber("Motor Position", motor.getPosition().getValueAsDouble());
SmartDashboard.putNumber("Motor Speed", motor.getVelocity().getValueAsDouble());
```

## Conclusion
Pretty large lesson, with a lot covered. For the tasks here, everything has been provided above. You will be filling out much of the intake subsystem. In the next module, we will setup the commands and button bindings for our intake.

## Lesson Completion
**Files that should be modified:** IntakeSubsystem.java

1. Remove your print statement from the Intake Subsystem constructor.

2. Create two motors in IntakeSubsystem. Name these motors ``roller`` and ``deploy``. Use the CANConstants you created previously to access the correct motorIDs. Put them both on a CANbus named "omega".

3. In the constructor, make a few configuration changes:
- Invert the deploy motor and set it to brake
- Set the roller motor to coast
- For the deploy, add Motion Magic configs. Velocity: 80, Acceleration: 200, Jerk: 1000
- Configure both motors with slot 0 configs. KP: .2, KI: 0, KD: .124, KV: 5, KA: 10
- Apply the corresponding configurations to both.

4. Create a VelocityVoltage control (velocity 0, slot 0), and a MotionMagicVoltage control (position 0, slot 0).

5. Create a function called ``moveDeploy()`` that takes a ``double position`` as an argument. Inside the function, set the deploy motor control to the MotionMagicVoltage with that position.

6. Create a function called ``runRoller()`` that takes a ``double velocity`` as an argument. Inside the function, set the roller motor control to the VelocityVoltage with that velocity.

7. In both of these functions, add print statements so that you can see when a motor is moved and with what position or velocity.

8. In ``periodic()``, use SmartDashboard to send both motors' speed and position to AdvantageScope.

### Footnotes
1. https://yagsl.yassrobotics.com/tune-and-extend/tune-pidf-gains
2. https://v6.docs.ctr-electronics.com/en/latest/docs/api-reference/device-specific/talonfx/motion-magic.html
3. https://www.chiefdelphi.com/t/wpilib-commands-v3-championship-conference/519702/50