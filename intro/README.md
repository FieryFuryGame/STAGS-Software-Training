# Module 01 - Course Introduction
This first module (modules sound more fancy than lessons) will introduce you to the Coderunner GUI, including AdvantageScope and the Simulated Driver Station. While not everything will be exactly the same as working with an actual robot, this is the closest you could possibly get. The lesson format is also explained here.

![The main Coderunner interface. It features a VSCodium pane, AdvantageScope pane, and Driver Station pane.](/intro/images/Coderunner%20Interface.png)

Each lesson will be loaded as a project in **VSCodium**, which is the text editor/IDE for this course. VSCodium is located in the top left pane of Coderunner. Each lesson will be built off of the SwerveWithPathplanner template from Cross The Road Electronics. The template includes code for a full swerve drivebase, along with setup for autonomous routines. This is the template that we've been using for multiple years on our actual robots, though it is modified significantly during the season.

In the top right pane (which you are reading this from), there are three separate applications. These applications can be selected on the top bar.

- **AdvantageScope**, which is used to visualize information being sent by the robot to the Driver Station. We will use this extensively when verifying that robot code has run correctly.

- **PathPlanner**, which is used to construct autonomous routines. We have also tested other software for this, but it's a good starting point and is very well established in FRC.

- **Preview**, which is where you will be able to read the lessons. (Hello!)

Finally, we have the bottom pane, which is the **Driver Station**. This is where you can start the robot simulation, read the console, and set an auto routine. You can view these different functions by clicking the buttons located on the very left of the driver station.

The robot can be controlled with either an Xbox controller, or with your keyboard, which will be mapped to different Xbox controller buttons. When controlling the actual robot, we will be using two Xbox controllers. A controller is recommended, but isn't required.

One important note is that lessons are not saved. **If you close a lesson, then all progress will be reverted from that lesson.**

The rest of this lesson will have you start the simulated robot and display it in AdvantageScope, drive it for a bit, and then run an auto.

## Lesson Completion
**Files that should be modified:** None!
1. Start the simulated robot by clicking the green start button in the Driver Station.
2. Open the AdvantageScope view, and click **2D Field** at the top. Looking at the left sidebar, all of the information sent by the simulated robot should be displayed.
3. In the left sidebar, click **DriveState**, and then drag Pose to the bottom "Poses" location. You should now be able to see a box representing the robot's position. It is located in the corner of the field.
4. Enable the robot, and then use the Driver Station controller pane to drive the robot around.
5. Disable the robot, and then change the robot mode to **Auto**. The auto is set by default to one named **Tests**. Enable the robot, and it will drive and rotate on it's own until the path is finished.
6. Disable the robot and stop the simulation.
7. **Extra:** Open the PathPlanner pane and view the path named SimplePath.

![AdvantageScope window when finished with the lesson.](/intro/images/AdvantageScope-Finished.png)