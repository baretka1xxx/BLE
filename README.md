[![Android build](https://img.shields.io/badge/android-Kotlin-orange.svg)](https://developer.android.com/kotlin)

# BLE

A simple Android application that allows users to scan nearby Bluetooth Low Energy (BLE) devices, connect to them, read data, and disconnect when finished.  
The app is designed specifically to work with the Xiaomi Temperature and Humidity Monitor 2, allowing users to monitor temperature, humidity, and battery level in real time.  
Built using Jetpack Compose and MVI architecture, it demonstrates clean state management, navigation, and BLE communication.

---

## Features

* Scan for nearby BLE devices  
* Connect and disconnect from selected device  
* Read temperature, humidity, and battery level data  
* Works with Xiaomi Temperature and Humidity Monitor 2  
* Requires user to grant Nearby Devices permission and enable Bluetooth before scanning  
* Built with Jetpack Compose using MVI pattern for state handling  
* Dependency injection with Hilt  
* Navigation handled via Navigation Compose  
* Android 12+ Splash Screen API integration  

---

## Architecture

* **Presentation:** Jetpack Compose UI with MVI pattern for reactive state updates  
* **Domain:** Use cases encapsulating BLE operations and device logic  
* **Data:** Repository layer managing BLE connections and data reading  

---

## Key Dependencies

* **Jetpack Compose** – Modern declarative UI toolkit  
* **Navigation Compose** – Handles in-app navigation  
* **Hilt** – Dependency injection  
* **AndroidX SplashScreen** – Modern splash screen API  
* **Bluetooth / BLE APIs** – Native Android BLE scanning and connection handling  
* **Coroutines + Flow** – Asynchronous and reactive data handling  

---

## Permissions

Before scanning, the app requires:

* **Bluetooth to be enabled**  
* **Nearby Devices permission** (for BLE scanning and connecting)  

The app handles permission requests and prompts the user if Bluetooth is disabled.

---

## Setup

1. Clone the repository:

```bash
git clone https://github.com/baretka1xxx/BLE.git
cd BLE
