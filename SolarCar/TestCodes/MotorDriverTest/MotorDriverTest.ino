// Define the Arduino pins connected to the L298N module
const int enablePinA = 9;  // ENA pin connected to Arduino PWM pin 9
const int inputPin1 = 8;   // IN1 pin connected to Arduino digital pin 8
const int inputPin2 = 7;   // IN2 pin connected to Arduino digital pin 7
const int enablePinB = 10;  // ENA pin connected to Arduino PWM pin 9
const int inputPin3 = 11;   // IN1 pin connected to Arduino digital pin 8
const int inputPin4 = 12;   // IN2 pin connected to Arduino digital pin 7

void setup() {
  // Initialize the digital pins as outputs
  pinMode(enablePinA, OUTPUT);
  pinMode(inputPin1, OUTPUT);
  pinMode(inputPin2, OUTPUT);
  pinMode(enablePinB, OUTPUT);
  pinMode(inputPin3, OUTPUT);
  pinMode(inputPin4, OUTPUT);
}

void loop() {
  // Turn the motor on in one direction at full speed
  digitalWrite(inputPin1, HIGH);
  digitalWrite(inputPin2, LOW);
  analogWrite(enablePinA, 255); // Full speed
  digitalWrite(inputPin3, HIGH);
  digitalWrite(inputPin4, LOW);
  analogWrite(enablePinB, 255); // Full speed
  delay(2000); // Run for 2 seconds

  // Turn the motor off
  digitalWrite(inputPin1, LOW);
  digitalWrite(inputPin2, LOW);
  analogWrite(enablePinA, 0); // Stop
  digitalWrite(inputPin3, LOW);
  digitalWrite(inputPin4, LOW);
  analogWrite(enablePinB, 0); // Full speed
  delay(1000); // Wait for 1 second

}