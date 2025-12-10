package com.example.roboticarm;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Arrays;

public class SingleMotorControlActivity extends AppCompatActivity {

    private Button connectButton;
    private Button testButton;
    private Button enableButton;
    private SeekBar angleSeekBar;
    private TextView angleLabel;
    private TextView connectionStatus;
    private TextView debugLog;
    private Spinner motorTypeSpinner;
    private EditText motorIdEdit;

    private RobotCom robot = new RobotCom();
    private boolean isConnected = false;
    private String deviceIP;
    private int currentAngle = 180;
    private int currentRpm = 10;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_motor);

        // Get the IP address passed from DeviceList
        deviceIP = getIntent().getStringExtra("ip_add");
        if (deviceIP == null || deviceIP.isEmpty()) {
            deviceIP = "192.168.4.1"; // fallback default
        }

        initializeViews();
        setupSpinner();
        setupButtons();
        setupAngleControl();

        appendDebugLog("App started. Target IP: " + deviceIP);
    }

    private void initializeViews() {
        connectButton = findViewById(R.id.bt_connect);
        angleSeekBar = findViewById(R.id.sb_angle);
        angleLabel = findViewById(R.id.tv_angleLabel);
        motorTypeSpinner = findViewById(R.id.sp_motorType);
        motorIdEdit = findViewById(R.id.et_motorId);
        connectionStatus = findViewById(R.id.tv_connectionStatus);
        debugLog = findViewById(R.id.tv_debugLog);
        testButton = findViewById(R.id.bt_test);
        enableButton = findViewById(R.id.bt_enable);

        // Initially disable controls
        setControlsEnabled(false);
    }

    private void setupSpinner() {
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            new String[] { "AX12", "AX18", "MX28", "MX64", "MX106" }
        );
        typeAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );
        motorTypeSpinner.setAdapter(typeAdapter);
    }

    private void setupButtons() {
        connectButton.setOnClickListener(v -> {
            if (!isConnected) {
                connectToDevice();
            } else {
                disconnectFromDevice();
            }
        });

        testButton.setOnClickListener(v -> sendTestCommand());
        enableButton.setOnClickListener(v -> enableMotor());
    }

    private void setupAngleControl() {
        angleSeekBar.setMax(300);
        angleSeekBar.setProgress(currentAngle);
        updateAngleLabel();

        angleSeekBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(
                    SeekBar seekBar,
                    int progress,
                    boolean fromUser
                ) {
                    if (fromUser) {
                        currentAngle = progress;
                        updateAngleLabel();
                        if (isConnected) {
                            sendPosition();
                        }
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            }
        );
    }

    private void connectToDevice() {
        connectButton.setEnabled(false);
        connectButton.setText("Connecting...");
        appendDebugLog("=== Starting Connection ===");
        appendDebugLog("Connecting to: " + deviceIP + ":7777");

        showToast("Connecting to " + deviceIP);

        new Thread(() -> {
            try {
                appendDebugLog("Creating TCP connection...");
                robot.openTcp(deviceIP);

                // Wait for connection to establish
                appendDebugLog("Waiting 3 seconds for connection...");
                Thread.sleep(3000);

                // Check if TCP client was created
                if (robot.mTcpClient == null) {
                    throw new Exception("TCP client is null");
                }

                if (robot.mTcpClient.socket == null) {
                    throw new Exception("Socket is null");
                }

                if (!robot.mTcpClient.socket.isConnected()) {
                    throw new Exception("Socket not connected");
                }

                appendDebugLog("TCP connection established successfully");
                appendDebugLog(
                    "Socket connected: " + robot.mTcpClient.socket.isConnected()
                );
                appendDebugLog(
                    "Local: " + robot.mTcpClient.socket.getLocalSocketAddress()
                );
                appendDebugLog(
                    "Remote: " +
                        robot.mTcpClient.socket.getRemoteSocketAddress()
                );

                mainHandler.post(this::onConnectionSuccess);
            } catch (Exception e) {
                appendDebugLog("Connection failed: " + e.getMessage());
                Log.e("MotorControl", "Connection failed", e);
                mainHandler.post(() -> onConnectionFailed(e.getMessage()));
            }
        })
            .start();
    }

    private void onConnectionSuccess() {
        isConnected = true;
        connectButton.setText("Disconnect");
        connectButton.setEnabled(true);
        testButton.setEnabled(true);
        enableButton.setEnabled(true);
        setControlsEnabled(true);
        connectionStatus.setText("Status: Connected");
        connectionStatus.setTextColor(
            getResources().getColor(android.R.color.holo_green_dark)
        );
        appendDebugLog("=== CONNECTION SUCCESS ===");
        showToast("Connected! Try test commands first.");
    }

    private void onConnectionFailed(String error) {
        isConnected = false;
        connectButton.setText("Connect");
        connectButton.setEnabled(true);
        testButton.setEnabled(false);
        enableButton.setEnabled(false);
        setControlsEnabled(false);
        connectionStatus.setText("Status: Failed");
        connectionStatus.setTextColor(
            getResources().getColor(android.R.color.holo_red_dark)
        );
        appendDebugLog("=== CONNECTION FAILED ===");
        showToast("Connection failed: " + error);
    }

    private void sendTestCommand() {
        if (!isConnected) return;

        appendDebugLog("=== SENDING TEST COMMAND ===");

        new Thread(() -> {
            try {
                // Simple LUCI test packet
                byte[] testPacket = {
                    0,
                    0,
                    2,
                    (byte) 254,
                    0,
                    0,
                    0,
                    0,
                    1,
                    0,
                    0,
                };

                appendDebugLog("Test packet: " + bytesToHex(testPacket));

                if (
                    robot.mTcpClient != null && robot.mTcpClient.sWriter != null
                ) {
                    robot.mTcpClient.sendMessage(testPacket);
                    appendDebugLog("Test packet sent via DataOutputStream");

                    Thread.sleep(500);

                    // Try to read response
                    byte[] response = robot.mTcpClient.readMessage();
                    appendDebugLog("Response length: " + response.length);
                    if (response.length > 0) {
                        appendDebugLog("Response: " + bytesToHex(response));
                    } else {
                        appendDebugLog("No response received");
                    }
                } else {
                    appendDebugLog("ERROR: TCP client or writer is null");
                }
            } catch (Exception e) {
                appendDebugLog("Test command error: " + e.getMessage());
                Log.e("MotorControl", "Test command failed", e);
            }
        })
            .start();
    }

    private void enableMotor() {
        if (!isConnected) return;

        String motorIdText = motorIdEdit.getText().toString().trim();
        if (motorIdText.isEmpty()) {
            showToast("Enter Motor ID first");
            return;
        }

        appendDebugLog("=== ENABLING MOTOR ===");

        new Thread(() -> {
            try {
                int id = Integer.parseInt(motorIdText);
                appendDebugLog("Enabling motor ID: " + id);

                byte[] ids = new byte[] { (byte) id };
                byte[] enables = new byte[] { 1 };

                appendDebugLog("Calling writeEnableSyncAxMx...");
                robot.writeEnableSyncAxMx(ids, enables, 222222);

                appendDebugLog("Enable command sent");

                Thread.sleep(500);

                mainHandler.post(() -> showToast("Motor enable command sent"));
            } catch (Exception e) {
                appendDebugLog("Enable motor error: " + e.getMessage());
                Log.e("MotorControl", "Enable motor failed", e);
                mainHandler.post(() ->
                    showToast("Enable failed: " + e.getMessage())
                );
            }
        })
            .start();
    }

    private void sendPosition() {
        if (!isConnected) return;

        String motorIdText = motorIdEdit.getText().toString().trim();
        if (motorIdText.isEmpty()) {
            showToast("Enter Motor ID first");
            return;
        }

        appendDebugLog("=== SENDING POSITION ===");

        new Thread(() -> {
            try {
                int id = Integer.parseInt(motorIdText);
                if (id < 0 || id > 253) {
                    mainHandler.post(() -> showToast("Motor ID must be 0-253"));
                    return;
                }

                byte motorId = (byte) id;
                String type = (String) motorTypeSpinner.getSelectedItem();
                byte motorTypeByte;
                int angleMax = 300;

                // Determine motor type and limits
                if ("AX12".equals(type) || "AX18".equals(type)) {
                    motorTypeByte = robot.MOTORTYPES.AX12;
                    angleMax = 300;
                } else if ("MX28".equals(type)) {
                    motorTypeByte = robot.MOTORTYPES.MX28;
                    angleMax = 360;
                } else if ("MX64".equals(type)) {
                    motorTypeByte = robot.MOTORTYPES.MX64;
                    angleMax = 360;
                } else {
                    motorTypeByte = robot.MOTORTYPES.MX106;
                    angleMax = 360;
                }

                int adjustedAngle = Math.min(currentAngle, angleMax);

                appendDebugLog("Motor ID: " + id);
                appendDebugLog(
                    "Motor Type: " + type + " (byte: " + motorTypeByte + ")"
                );
                appendDebugLog("Target Angle: " + adjustedAngle + "°");
                appendDebugLog("RPM: " + currentRpm);

                // Send position command
                byte[] ids = new byte[] { motorId };
                byte[] types = new byte[] { motorTypeByte };
                double[] degrees = new double[] { (double) adjustedAngle };
                double[] rpms = new double[] { (double) currentRpm };

                appendDebugLog("Calling writeDegreesSyncAxMx...");
                robot.writeDegreesSyncAxMx(ids, types, degrees, rpms, 222222);

                appendDebugLog("Position command sent successfully");
            } catch (NumberFormatException e) {
                appendDebugLog("Invalid Motor ID format: " + e.getMessage());
                mainHandler.post(() -> showToast("Invalid Motor ID"));
            } catch (Exception e) {
                appendDebugLog("Position command error: " + e.getMessage());
                Log.e("MotorControl", "Position command failed", e);
                mainHandler.post(() ->
                    showToast("Command failed: " + e.getMessage())
                );
            }
        })
            .start();
    }

    private void disconnectFromDevice() {
        appendDebugLog("=== DISCONNECTING ===");

        try {
            if (robot.mTcpClient != null) {
                robot.mTcpClient.stopClient();
            }
        } catch (Exception e) {
            appendDebugLog("Disconnect error: " + e.getMessage());
        }

        isConnected = false;
        connectButton.setText("Connect");
        testButton.setEnabled(false);
        enableButton.setEnabled(false);
        setControlsEnabled(false);
        connectionStatus.setText("Status: Disconnected");
        connectionStatus.setTextColor(
            getResources().getColor(android.R.color.holo_red_dark)
        );
        appendDebugLog("Disconnected");
        showToast("Disconnected");
    }

    private void setControlsEnabled(boolean enabled) {
        angleSeekBar.setEnabled(enabled);
        angleLabel.setEnabled(enabled);
        motorTypeSpinner.setEnabled(enabled);
        motorIdEdit.setEnabled(enabled);
    }

    private void updateAngleLabel() {
        angleLabel.setText("Angle: " + currentAngle + "°");
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void appendDebugLog(final String message) {
        Log.d("MotorDebug", message);
        mainHandler.post(() -> {
            if (debugLog != null) {
                String currentText = debugLog.getText().toString();
                String timestamp =
                    java.text.DateFormat.getTimeInstance().format(
                        new java.util.Date()
                    );
                debugLog.setText(
                    currentText + "\n[" + timestamp + "] " + message
                );

                // Auto-scroll to bottom
                debugLog.post(() -> {
                    android.view.ViewParent parent = debugLog.getParent();
                    if (parent instanceof ScrollView) {
                        ((ScrollView) parent).fullScroll(
                            android.view.View.FOCUS_DOWN
                        );
                    }
                });
            }
        });
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02X ", b));
        }
        return hex.toString().trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isConnected) {
            disconnectFromDevice();
        }
    }
}
