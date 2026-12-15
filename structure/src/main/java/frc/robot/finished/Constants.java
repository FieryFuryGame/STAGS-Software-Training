package frc.robot.finished;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;

public class Constants {

    public static final class FieldConstants {
        public static final Pose2d blueHubCenter = new Pose2d(4.625, 4.025, Rotation2d.kZero);
        public static final Pose2d redHubCenter = new Pose2d(11.925, 4.025, Rotation2d.kZero);

        public static final Pose2d blueLeft = new Pose2d(2.085, 6.111, Rotation2d.kZero);
        public static final Pose2d blueRight = new Pose2d(2.085, 2.035, Rotation2d.kZero);
        public static final Pose2d redLeft = new Pose2d(14.51, 2.035, Rotation2d.kZero);
        public static final Pose2d redRight = new Pose2d(14.51, 6.111, Rotation2d.kZero);
    }

    public static final class CANConstants {
        public static final int intakeRollerMotorID = 9;
        public static final int intakeDeployMotorID = 10;
    }
}
