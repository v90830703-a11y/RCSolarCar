

// CSC-111-E Project Simulation
// RC Solar Car with Gyro & Speed Math Model (Java version)
// Description: Simulates RC control input (-100 to 100) with speed and orientation output.

import javax.swing.*;

public class SolarCarMain {
    protected static final int STEPMS = 10;

    public static void main(String[] args) {

        SolarCar car = new SolarCar();
        JoystickWindow JoystickObj = new JoystickWindow(car);

        while (true) {
            try {
                // update simulation
                car.nextStep(JoystickObj.CH2, -JoystickObj.CH1);

                // update car panel position
                JoystickObj.carPanel.updateCarPosition(car.Cardx, car.Cardy, car.orientation);

                // update telemetry
                JoystickObj.speedLabel.setText(String.format("Speed: %.2f m/s", car.getSpeed()));
                JoystickObj.orientationLabel.setText(String.format("Orientation: %.1f°", car.getOrientation()));
                JoystickObj.batteryLabel.setText(String.format("Battery: %.1f%%", car.getBatteryLevel()));

                Thread.sleep(STEPMS);
            }

            catch (Exception e) {
                System.out.println(e.getMessage());
                break;
            }
        }

    }
}


