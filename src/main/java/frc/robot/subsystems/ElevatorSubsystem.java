package frc.robot.subsystems;

import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.RunCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import frc.robot.Constants.DriveConstants;
import edu.wpi.first.wpilibj.Servo;

public class ElevatorSubsystem extends SubsystemBase{

    private final SparkMax m_elevatorMotorOne;

    private final DigitalInput m_elevatorTopLimit;
    private final DigitalInput m_elevatorBottomLimit;
    private final DigitalInput m_elevatorLevelOneLimit;
    private final DigitalInput m_elevatorLevelTwoLimit;

    private boolean m_climbLevelOneRequested;
    private boolean m_climbLevelTwoRequested;

    //private boolean m_elevatorFullRequested = false;
    //private boolean m_elevatorAutoRequested = false;

    public ElevatorSubsystem(){

        m_elevatorMotorOne = new SparkMax(Constants.DriveConstants.kElevatorMotorOneCanId, MotorType.kBrushless); 

        m_elevatorTopLimit = new DigitalInput(Constants.DriveConstants.dElevatorTopLimitSwitchPort);
        m_elevatorBottomLimit = new DigitalInput(Constants.DriveConstants.dElevatorBottomLimitSwitchPort);
        m_elevatorLevelOneLimit = new DigitalInput(Constants.DriveConstants.dElevatorLevelOneLimitSwitchPort);
        m_elevatorLevelTwoLimit = new DigitalInput(Constants.DriveConstants.dElevatorLevelTwoLimitSwitchPort);
    }

    @Override
   public void periodic() {
    if(!DriverStation.isAutonomous()) {
        moveElevator(m_climbLevelOneRequested, m_climbLevelTwoRequested);
    }
   }

   public void moveElevator(boolean climbLevelOneRequested, boolean climbLevelTwoRequested) {
        if(climbLevelOneRequested) {
            climbLevelOne();
        } else if(climbLevelTwoRequested) {
            climbLevelTwo();
        } /*else {
            m_elevatorMotorOne.set(0);
        }*/
   }


    public Command climbLevelOne() {
            return new Command() {

            @Override
            public boolean isFinished() {
                return m_elevatorLevelOneLimit.get() || m_elevatorTopLimit.get();
            }

            @Override
            public void initialize() {}

            @Override
            public void execute() {
                m_elevatorMotorOne.set(0.25);
            }

            @Override
            public void end(boolean interuppted)  {
                m_elevatorMotorOne.set(0);
                boolean m_climbLevelOneRequested = false;
            }
        };
    }

    public Command climbLevelTwo() {
            return new Command() {

            @Override
            public boolean isFinished() {
                return m_elevatorLevelTwoLimit.get() || !m_elevatorBottomLimit.get();
            }

            @Override
            public void initialize() {}

            @Override
            public void execute() {
                m_elevatorMotorOne.set(-0.25);
            }

            @Override
            public void end(boolean interuppted)  {
                m_elevatorMotorOne.set(0);
                boolean m_climbLevelTwoRequested = false;
            }
        };
        }


    public void manualClimb(boolean climbUp, boolean climbDown) {
       if(climbUp && m_elevatorTopLimit.get()) {
        m_elevatorMotorOne.set(-0.3);
       } else if (climbDown && m_elevatorBottomLimit.get()) {
        m_elevatorMotorOne.set(0.3);}
        else if (m_elevatorBottomLimit.get()){
        m_elevatorMotorOne.set(0.05);
       } else {
        m_elevatorMotorOne.set(0);
       }
    }
    

    public void updateWithControls(boolean climbLevelOneRequested, boolean climbLevelTwoRquested) {
        m_climbLevelOneRequested = climbLevelOneRequested;
        m_climbLevelTwoRequested = climbLevelTwoRquested;
    }
}
