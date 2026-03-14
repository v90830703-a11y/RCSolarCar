const int pinDone = 7;
const int pinCharging =6;
const int pinBatteryVoltage = A2;
const int pinVBattery = A3;
const int pin5V = A4;
const int pinPowerEnable = 9;

void setup() {
  // put your setup code here, to run once:
  pinMode(pinDone,INPUT);
  pinMode(pinCharging,INPUT);
  pinMode(pinBatteryVoltage,INPUT);
  pinMode(pinVBattery-,INPUT);
  pinMode(pin5V,INPUT);
  pinMode(pinPowerEnable,OUTPUT);
  Serial.begin(9600);

}

void loop() {
  // put your main code here, to run repeatedly:
  Serial.print(digitalRead(pinDone));
  Serial.println();
  Serial.print(digitalRead(pinCharging));
  Serial.println();
  Serial.print(analogRead(pinBatteryVoltage));
  Serial.println();
  Serial.print(analogRead(pinVBattery-));
  Serial.println();
  Serial.print(analogRead(pin5V));
  Serial.println();
  Serial.println();
  analogWrite(pinPowerEnable,255);
  delay(1000);
  

}
