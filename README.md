# Assignment Six – Q2: Compass & Digital Level

## Overview
**Compass & Digital Level** is an interactive Android app that visualizes real-time sensor data using **Jetpack Compose**, **Canvas**, and **device motion sensors**.  
The app provides both a functional **compass** (using magnetometer + accelerometer) and a **digital level** (using gyroscope), wrapped in a fun and visually engaging UI.

---

## Features
- 🧭 **Compass**
  - Uses **magnetometer** + **accelerometer** to compute the device’s heading
  - Displays a rotating compass needle using **Canvas** or **Image rotation**
  - Smooth, animated orientation changes for a natural feel

- 🎚️ **Digital Level**
  - Uses **gyroscope** readings to calculate **roll** and **pitch**
  - Displays tilt values in degrees
  - Visual level indicator that adjusts as the device tilts

- 🎨 **Engaging UI**
  - Animated needle & responsive level indicators  
  - Color changes and motion effects for an enjoyable user experience  

---

## How It Works
### Compass Calculation
- The **accelerometer** provides the gravity vector  
- The **magnetometer** provides Earth’s magnetic field  
- These vectors are combined to generate a **rotation matrix**, then converted into a **compass heading (azimuth)**  
- The heading value rotates the compass needle in real time

### Digital Level Calculation
- The **gyroscope** gives angular velocity around each axis  
- Roll = rotation around X-axis  
- Pitch = rotation around Y-axis  
- These values update the level indicators live

---

## How to Run
```bash
git clone https://github.com/cangokmen/CS501-AssignmentSixQ2
# Open in Android Studio and run on an emulator or physical device
```

## How to Use

1. **Launch the app** — the compass needle will immediately point toward magnetic north.
2. **Rotate your phone** to observe:
   - The compass needle rotating smoothly  
   - Heading values updating in real time  
3. **Tilt your phone forward, backward, or sideways** to view:
   - Roll and pitch values  
   - Digital level visual feedback  
4. **Enjoy** the clean, animated, sensor-driven UI!
