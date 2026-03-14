
#include <IBusBM.h>
#include <LibPrintf.h> 
IBusBM ibusRc;

HardwareSerial& ibusRcSerial = Serial1;
HardwareSerial& debugSerial = Serial;

// Define the Arduino pins connected to the L298N module
const int enablePinA = 2;  // ENA pin connected to Arduino PWM pin 9
const int inputPin1 = 22;   // IN1 pin connected to Arduino digital pin 8
const int inputPin2 = 23;   // IN2 pin connected to Arduino digital pin 7
const int enablePinB = 3;  // ENA pin connected to Arduino PWM pin 9
const int inputPin3 = 25;   // IN1 pin connected to Arduino digital pin 8
const int inputPin4 = 24;   // IN2 pin connected to Arduino digital pin 7

//Define the pins connected to Solar Charging Control Module
const int pinDone = 0;
const int pinCharging = 1;
const int pinBatteryVoltage = A0;
const int pinVBatteryNegative = A1;
const int pinRelayEnable = 4;



//Read RC Channels
int readChannel(byte channelInput, int minLimit, int maxLimit, int defaultValue){
  uint16_t ch = ibusRc.readChannel(channelInput);
  if (ch < 100) return defaultValue;
  return map(ch, 1000, 2000, minLimit, maxLimit);
}


//Read RC switches
bool readSwitch(byte channelInput, bool defaultValue){
  int intDefaultValue = (defaultValue)? 100: 0;
  int ch = readChannel(channelInput, 0, 100, intDefaultValue);
  return (ch > 50);
}


//setup codes
void setup() {
  // put your setup code here, to run once:
  debugSerial.begin(74880);
  ibusRc.begin(ibusRcSerial);
  pinMode(enablePinA, OUTPUT);
  pinMode(inputPin1, OUTPUT);
  pinMode(inputPin2, OUTPUT);
  pinMode(enablePinB, OUTPUT);
  pinMode(inputPin3, OUTPUT);
  pinMode(inputPin4, OUTPUT);

  pinMode(pinDone, INPUT);
  pinMode(pinCharging, INPUT);
  pinMode(pinBatteryVoltage, INPUT);
  pinMode(pinVBatteryNegative, INPUT);
  pinMode(pinRelayEnable, OUTPUT);

  //close relay circuit
  digitalWrite(pinRelayEnable, HIGH);

}

//receiver algorithm below, find our power output because this car does not have steering
void calculateAndDrive(int CH1Value, int CH2Value){
  int percentage1 = abs(CH1Value);
  int percentage2 = abs(CH2Value);
  if (CH2Value >5 || CH2Value <-5){
    int calculation1;
    int calculation2;
    if (CH1Value <5 && CH1Value >-5){   //moves backward and forward 
      CH1Value = 0; //goes straightforward
      int powerLeft = map(percentage2, 0, 100, 0, 255);
      int powerRight = map(percentage2, 0, 100, 0, 255);
      if (CH2Value > 5){//forward
        digitalWrite(inputPin1, LOW);
        digitalWrite(inputPin2, HIGH);
        analogWrite(enablePinA, powerLeft); 
        digitalWrite(inputPin3, LOW);
        digitalWrite(inputPin4, HIGH);
        analogWrite(enablePinB, powerRight); 
      }
      
      if (CH2Value < -5){//backward
        digitalWrite(inputPin1, HIGH);
        digitalWrite(inputPin2, LOW);
        analogWrite(enablePinA, powerLeft); 
        digitalWrite(inputPin3, HIGH);
        digitalWrite(inputPin4, LOW);
        analogWrite(enablePinB, powerRight); 
      }

    }
  }

  else{
    CH2Value = 0;
    int powerLeft = map(percentage1, 0, 100, 0, 255);
    int powerRight = map(percentage1, 0, 100, 0, 255);

    if (CH1Value >5 || CH1Value <-5){ //rotates

      if (CH1Value >5){  //joystick right, turns right

        digitalWrite(inputPin1, LOW);
        digitalWrite(inputPin2, HIGH);
        analogWrite(enablePinA, 255); 
        digitalWrite(inputPin3, LOW);
        digitalWrite(inputPin4, HIGH);
        analogWrite(enablePinB, 0);
      }
      if (CH1Value <-5){  //joystick left, turns left
        digitalWrite(inputPin1, LOW);
        digitalWrite(inputPin2, HIGH);
        analogWrite(enablePinA, 0); 
        digitalWrite(inputPin3, LOW);
        digitalWrite(inputPin4, HIGH);
        analogWrite(enablePinB, 255); 
      }

    }else{
      CH1Value = 0;   //stationary
      digitalWrite(inputPin1, LOW);
      digitalWrite(inputPin2, LOW);
      analogWrite(enablePinA, 0); 
      digitalWrite(inputPin3, LOW);
      digitalWrite(inputPin4, LOW);
      analogWrite(enablePinB, 0); 
    }
  }
}




//execute main code
void loop() {
  //Read RC and drive
  int CH1Value = readChannel(0, -100, 100, 0);
  int CH2Value = readChannel(1, -100, 100, 0);
  Serial.print(CH1Value);
  Serial.print(" ");
  Serial.print(CH2Value);
  Serial.print("\n");
  calculateAndDrive(CH1Value,CH2Value);

  //Read Solar Power Charging Module
  Serial.print(digitalRead(pinDone));
  Serial.println();
  Serial.print(digitalRead(pinCharging));
  Serial.println();
  Serial.print(analogRead(pinBatteryVoltage));
  Serial.println();
  Serial.print(analogRead(pinVBatteryNegative));
  Serial.println();
  Serial.println();



//cause why not
  delay(20);


}
