import java.util.ArrayList;
import java.lang.Math;
import java.util.List;

class SolarCar { //implement tangential system
    final double PI = Math.PI;
    double stepInSecond = SolarCarMain.STEPMS / 1000.0;
    //Solar car stats
    private final double MAXPOWER = 20; // in watt
    private final double MAXRPM = 8; // rotations per second
    private final double TIREDIAMETER = 0.06;  // tire diameter in meters
    private final double TIREPERIMETER = 3.1415926 * TIREDIAMETER;
    private final double MAXSPEED = TIREPERIMETER * MAXRPM; // max speed
    private final double BATTERYCAPACITY = 3.4 * 3.7 * 60 * 60;
    private final double CARMASS = 2.5;
    private final double EFFICIENCY = 0.15;
    private final double UNREALISTICCHARGINGRATE = 5;
    private final double MAXCENTRIPITALFORCE = 5;



    // Car state
    double speed;
    double orientation;
    double batteryLevel;

    private double tangentialAcceleration;
    private double angularSpeed;

    private double[] powerLog;
    private ArrayList<Double> speedHistory;

    public double Cardx;
    public double Cardy;



    public SolarCar() {
        speed = 0;
        orientation = PI/2;
        angularSpeed = 0;
        tangentialAcceleration = 0;
        batteryLevel = 100;

        powerLog = new double[100];
        speedHistory = new ArrayList<>();

        Cardx = 0;
        Cardy = 0;
    }

    //Friction function
    private double getFriction(){
        double v = speed;
        //when speed <= 0.3, constant friction 3N
        //when speed >0.3, friction increases with speed exponentially
        double f;
        if(v<0){v=0;}
        if (v<=0.3){
            return f=3;
        }
        f = Math.pow(v-0.3,2)+3;
        return f;
    }


    private double getRotationRadius(double ch2){
        // compute centripetal acceleration target from input
        double absInput = Math.abs(ch2);
        if (absInput < 1e-6) {
            return Double.POSITIVE_INFINITY; // no turning command -> infinite radius
        }

        // map input 0-100 to a centripetal acceleration magnitude
        double a = (absInput / 100.0) * (MAXCENTRIPITALFORCE / CARMASS); // m/s^2
        if (a <= 1e-9) {
            return Double.POSITIVE_INFINITY;
        }

        // if speed is nearly zero, radius is meaningless -> return infinity (no rotation)
        if (Math.abs(speed) < 1e-6) {
            return Double.POSITIVE_INFINITY;
        }

        double r = (speed * speed) / a; // r = v^2 / a
        // keep sign information: positive radius for right, negative for left
        return ch2 >= 0 ? r : -r;
    }


    //main physics update
    public void nextStep(int Channel1, int Channel2) {
        double CH1Power = 0;
        double CH2Power = 0;
        double totalChannelInput = Math.sqrt(Channel1*Channel1 + Channel2*Channel2);
        double totalPower = totalChannelInput / 100.0 * MAXPOWER;

        if (totalChannelInput > 0) {
            CH1Power = totalPower * Channel1 / totalChannelInput;
            CH2Power = totalPower * Channel2 / totalChannelInput;
        }

        // Linear motion
        // avoid division by zero and huge forces at near-zero speeds by using abs(speed)
        double vForForce = Math.max(Math.abs(speed), 0.1); // m/s, use abs to compute motor force safely
        double motorForce = 0;
        // P = F * v  -> F = P / v  (when motor provides power); preserve sign of CH1Power
        motorForce = CH1Power / vForForce;


        // friction oppose motion
        double motionSign = 0;
        if (Math.abs(speed) > 1e-6) motionSign = Math.signum(speed);
        else motionSign = (CH1Power == 0) ? 0 : Math.signum(CH1Power);


        double tangentialFriction = getFriction() * motionSign; // positive when opposing positive motion
        // net tangential force
        double tangentialForce = motorForce - tangentialFriction;

//        // limit max acceleration to avoid instability
        double maxAccel = 20.0; // m/s^2
        tangentialAcceleration = tangentialForce / CARMASS;
        if (tangentialAcceleration > maxAccel) tangentialAcceleration = maxAccel;
        if (tangentialAcceleration < -maxAccel) tangentialAcceleration = -maxAccel;

        speed += tangentialAcceleration * stepInSecond;

        // allow reverse speeds (negative) but clamp magnitude
        if (speed > MAXSPEED) speed = MAXSPEED;
        if (speed < -MAXSPEED) speed = -MAXSPEED;

        Cardx += speed * Math.cos(orientation) * stepInSecond;
        Cardy += speed * Math.sin(orientation) * stepInSecond;



        // Angular motion
        boolean rotating = Channel2 != 0 && Math.abs(speed) > 1e-6;
        if (rotating) {
            double rotationRadius = getRotationRadius(Channel2);

            // protect against infinite / zero radius
            if (Double.isFinite(rotationRadius) && Math.abs(rotationRadius) > 1e-6) {
                // angularSpeed (rad/s) = linear speed / radius
                angularSpeed = speed / rotationRadius;
            } else {
                angularSpeed = 0;
            }

            // integrate orientation (radians)
            orientation += angularSpeed * stepInSecond;
            orientation = (orientation + 2 * PI) % (2 * PI);
        }


        // battery update (rough) - use power consumed by motors scaled by efficiency
        batteryLevel += (UNREALISTICCHARGINGRATE - Math.abs(totalPower) / EFFICIENCY) / BATTERYCAPACITY * 100.0 * stepInSecond;

        if (batteryLevel < 0) batteryLevel = 0;
        if (batteryLevel > 100) batteryLevel = 100;

        if (!Double.isFinite(Cardx) || Math.abs(Cardx) > 1e6) Cardx = 0;
        if (!Double.isFinite(Cardy) || Math.abs(Cardy) > 1e6) Cardy = 0;

        //log
        speedHistory.add(speed);

        for (int i = 0; i < powerLog.length - 1; i++) {
            powerLog[i] = powerLog[i + 1];
        }
        powerLog[powerLog.length - 1] = totalPower;
    }



    public double getSpeed() { return speed; }
    public double getOrientation() {
        return orientation*180/Math.PI;
    }
    public double getBatteryLevel() { return batteryLevel; }


    public void printLogs() {

        //SPEED HISTORY COPY (to avoid ConcurrentModificationException)
        ArrayList<Double> speedCopy;
        synchronized (speedHistory) {
            speedCopy = new ArrayList<>(speedHistory);
        }

        System.out.println("SPEED HISTORY (m/s)");
        for (double v : speedCopy) {
            System.out.println(v);
        }

        //POWER LOG (rolling last 100 steps)
        System.out.println("POWER LOG (W)");
        for (double p : powerLog) {
            System.out.println(p);
        }
    }


}
