void setup() {
  // put your setup code here, to run once:

  pinMode(A0, INPUT);
  pinMode(A1, INPUT);
  Serial.begin(9600);
}

void loop() {
  // put your main code here, to run repeatedly:
  int currentValue = analogRead(A0);
  int voltageValue = analogRead(A1);
  currentValue = map(currentValue, 0, 1023, 0, 30);
  voltageValue = map(voltageValue, 0, 1023, 0, 25);
  Serial.print("v=");
  Serial.println(voltageValue);
  Serial.print("I=");
  Serial.println(currentValue);

  delay(500);
}
