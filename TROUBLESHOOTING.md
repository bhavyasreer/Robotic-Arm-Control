# Robotic Arm Motor Control - Troubleshooting Guide

## Common Issues and Solutions

### 1. Motor Not Responding to Slider Movement

#### Issue Description
- Device is discovered successfully
- Connection appears successful
- Moving the angle slider doesn't make the motor move

#### Root Causes & Solutions

**A. Wrong IP Address**
- **Problem**: The app was hardcoded to use `192.168.4.1` instead of the discovered device IP
- **Solution**: Updated `SingleMotorControlActivity.java` to use the IP passed from `DeviceList`
- **Check**: Verify the correct IP is being used in the connection logs

**B. Motor Not Enabled**
- **Problem**: Dynamixel motors need to be explicitly enabled before position commands work
- **Solution**: The updated code now sends enable commands before position commands
- **Check**: Look for "Enable command sent successfully" in logs

**C. Incorrect Motor Configuration**
- **Problem**: Wrong motor ID or type selected
- **Solution**: 
  - Verify motor ID matches your physical motor (usually 1-253)
  - Select correct motor type (AX12/AX18 for 300°, MX28/MX64/MX106 for 360°)
  - Check motor's DIP switch or configuration

**D. Connection Issues**
- **Problem**: TCP connection not properly established
- **Solution**: Added connection validation and error handling
- **Check**: Look for connection status messages and error logs

### 2. Connection Problems

#### Symptoms
- "Connection failed" messages
- Device discovered but can't connect
- Timeout errors

#### Solutions

**A. Network Configuration**
```
1. Ensure your Android device is connected to the robot's WiFi network
2. Check if the robot is in AP (Access Point) mode
3. Verify the robot's IP address (commonly 192.168.4.1 or 192.168.1.1)
4. Try manual IP entry if auto-discovery fails
```

**B. Firewall/Port Issues**
```
1. Robot should be listening on port 7777 (TCP)
2. Check if any firewall is blocking the connection
3. Test with a different Android device
```

**C. Robot Configuration**
```
1. Ensure robot firmware supports the LUCI protocol
2. Check if robot is properly powered on
3. Verify robot's network configuration
```

### 3. Motor Hardware Issues

#### Symptoms
- Connection successful but motor doesn't move
- Motor moves but not to correct angles
- Jerky or erratic movement

#### Solutions

**A. Power Supply**
```
1. Check motor power supply (typically 12V for MX series, 12V for AX series)
2. Verify current capacity is sufficient
3. Check power connections
```

**B. Motor Configuration**
```
1. Verify motor ID using Dynamixel Wizard or similar tool
2. Check motor's operating mode (should be position mode, not wheel mode)
3. Verify motor's angle limits are properly set
4. Check motor's communication baudrate (app uses 222222 bps)
```

**C. Physical Issues**
```
1. Check for mechanical obstructions
2. Verify motor mounting and alignment
3. Check for damaged gears or excessive load
```

### 4. Debugging Steps

#### Enable Debug Logging
1. Connect your Android device to computer
2. Open Android Studio or use ADB
3. Monitor logcat with filter: `MotorControl`
4. Look for connection and command logs

#### Test Sequence
```
1. Start app and scan for devices
2. Select discovered device
3. Press "Connect" button
4. Check connection status (should show "Connected" in green)
5. Enter motor ID (start with 1)
6. Select motor type (try AX12 first)
7. Move slider slowly and watch for motor movement
8. Check logs for any error messages
```

#### Manual Testing
```
1. Try different motor IDs (1, 2, 3, etc.)
2. Test with different motor types
3. Try smaller angle changes (10-20 degrees)
4. Test with different Android devices
5. Test connection from different distances
```

### 5. Updated Code Changes

The following issues were fixed in the updated code:

1. **IP Address**: Now uses discovered device IP instead of hardcoded `192.168.4.1`
2. **Connection Handling**: Added proper connection validation and error handling
3. **Motor Enable**: Motors are now enabled before sending position commands
4. **Error Messages**: Added detailed error messages and logging
5. **UI Feedback**: Added connection status display and better user feedback
6. **Input Validation**: Added validation for motor ID and angle ranges

### 6. Configuration Parameters

#### Default Values
- **Baudrate**: 222,222 bps
- **TCP Port**: 7777
- **Default RPM**: 10
- **Angle Range**: 0-300° (AX series), 0-360° (MX series)

#### Motor Types Supported
- **AX12**: 300° range, 12V power
- **AX18**: 300° range, 12V power  
- **MX28**: 360° range, 12V power
- **MX64**: 360° range, 12V power
- **MX106**: 360° range, 12V power

### 7. Still Having Issues?

If problems persist after trying these solutions:

1. **Check Robot Firmware**: Ensure it supports the LUCI protocol
2. **Test with Original Software**: Try with manufacturer's software first
3. **Hardware Test**: Use Dynamixel Wizard to test motors directly
4. **Network Analysis**: Use network tools to verify TCP communication
5. **Contact Support**: Provide debug logs and detailed problem description

### 8. Useful Log Messages

**Successful Operation:**
```
MotorControl: Starting connection to: [IP_ADDRESS]
MotorControl: Connection successful
MotorControl: Sending: ID=1, Type=AX12, Angle=90°, RPM=10
MotorControl: Position command sent successfully
```

**Common Error Patterns:**
```
MotorControl: Connection failed: [ERROR_MESSAGE]
MotorControl: Error sending position: [ERROR_MESSAGE]
TCP: C: Error: [NETWORK_ERROR]
```

Look for these patterns in the Android logs to identify specific issues.