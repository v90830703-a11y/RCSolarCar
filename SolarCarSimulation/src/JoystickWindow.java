import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class JoystickWindow extends JFrame {

    public int CH1 = 0;
    public int CH2 = 0;

    private int Width = 800;
    private int Height = 600;

    // telemetry
    public JLabel speedLabel;
    public JLabel orientationLabel;
    public JLabel batteryLabel;

    // car panel
    public CarPanel carPanel;

    SolarCar car;

    public JoystickWindow(SolarCar car) {
        this.car = car;

        setTitle("RC Solar Car Math & Gyro Simulation");
        setSize(Width, Height);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        carPanel = new CarPanel();
        add(carPanel, BorderLayout.CENTER);


        JPanel telemetry = new JPanel();
        telemetry.setLayout(new GridLayout(3,1));

        speedLabel = new JLabel("Speed: 0.00 m/s");
        orientationLabel = new JLabel("Orientation: 0°");
        batteryLabel = new JLabel("Battery: 100%");

        speedLabel.setFont(new Font("Arial", Font.BOLD, 18));
        orientationLabel.setFont(new Font("Arial", Font.BOLD, 18));
        batteryLabel.setFont(new Font("Arial", Font.BOLD, 18));

        telemetry.add(speedLabel);
        telemetry.add(orientationLabel);
        telemetry.add(batteryLabel);

        add(telemetry, BorderLayout.EAST);

        // --- JOYSTICK PANEL ---
        JoystickPanel joystick = new JoystickPanel();
        add(joystick, BorderLayout.SOUTH);

        // joystick output
        JLabel out = new JLabel("CH1: 0   CH2: 0", SwingConstants.CENTER);
        out.setFont(new Font("Arial", Font.BOLD, 20));
        add(out, BorderLayout.NORTH);

        // joystick mouse listeners
        joystick.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                joystick.updatePosition(e.getX(), e.getY());
                CH1 = joystick.getMappedX();
                CH2 = joystick.getMappedY();
                out.setText("CH1: " + CH1 + "   CH2: " + CH2);
            }
        });

        joystick.addMouseListener(new MouseAdapter() {
            public void mouseReleased(MouseEvent e) {
                joystick.resetPosition();
                CH1 = 0;
                CH2 = 0;
                out.setText("CH1: 0   CH2: 0");
            }
        });

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                System.out.println("\nSOLAR CAR LOGS");
                car.printLogs();
                System.out.println("<END>");
            }
        });

        revalidate();
        setVisible(true);
    }


    class CarPanel extends JPanel {

        public double x;
        public double y;

        private final int carWidth = 40;
        private final int carLength = 70;

        private final double SCALE = 50.0;   // 1 meter = 50 pixels

        public CarPanel() {
            setBackground(Color.WHITE);
        }

        public void updateCarPosition(double worldX, double worldY, double orientation) {

            // convert meters → pixels
            x = getWidth() / 2 + worldX * SCALE;
            y = getHeight() / 2 - worldY * SCALE;

            this.angle = orientation;
            repaint();
        }

        private double angle = 0;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setColor(Color.RED);

            // rotate car around center
            g2.translate(x, y);
            g2.rotate(-angle);   // negative because screen Y is flipped
            g2.fillRect(-carLength/2, -carWidth/2, carLength, carWidth);

            g2.rotate(angle);
            g2.translate(-x, -y);
        }
    }



    class JoystickPanel extends JPanel {

        private int knobX = 150;
        private int knobY = 150;
        private final int centerX = 150;
        private final int centerY = 150;
        private final int radius = 100;

        public JoystickPanel() {
            setPreferredSize(new Dimension(300, 300));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            g.setColor(Color.LIGHT_GRAY);
            g.fillOval(centerX - radius, centerY - radius, radius*2, radius*2);

            g.setColor(Color.BLUE);
            g.fillOval(knobX - 20, knobY - 20, 40, 40);
        }

        public void updatePosition(int mouseX, int mouseY) {
            int dx = mouseX - centerX;
            int dy = mouseY - centerY;
            double dist = Math.sqrt(dx*dx + dy*dy);

            if (dist > radius) {
                double s = radius / dist;
                dx *= s;
                dy *= s;
            }

            knobX = centerX + dx;
            knobY = centerY + dy;
            repaint();
        }

        public void resetPosition() {
            knobX = centerX;
            knobY = centerY;
            repaint();
        }

        public int getMappedX() {
            return (int) Math.round((knobX - centerX) / (double)radius * 100);
        }

        public int getMappedY() {
            return (int) Math.round(-(knobY - centerY) / (double)radius * 100);
        }
    }

}


