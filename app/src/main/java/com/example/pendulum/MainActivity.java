//package com.example.pendulum;
//
//import android.content.Context;
//import android.hardware.Sensor;
//import android.hardware.SensorEvent;
//import android.hardware.SensorEventListener;
//import android.hardware.SensorManager;
//import android.os.Bundle;
//import android.os.SystemClock;
//import android.widget.EditText;
//import android.widget.TextView;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//public class MainActivity extends AppCompatActivity implements SensorEventListener {
//
//    // Sensors
//    SensorManager sensorManager;
//    Sensor gyroscope;
//    PendulumGraphView graphView;
//
//    // State
//    boolean running = false;
//
//    // Angle integration
//    double angle = 6.0;
//    double lastAngle = 0.0;
//    long lastTimestamp = 0;
//
//    // Gyro bias removal
//    double gyroBias = 0;
//    static final double BIAS_ALPHA = 0.01;
//
//    // Detection
//    static final double ANGLE_THRESHOLD = 0.5;
//    static final long MIN_PERIOD_MS = 600;
//
//    // Oscillation timing
//    long experimentStartTime = 0;
//    long firstPeakTime = 0;
//    long lastPeakTime = 0;
//    int oscillations = 0;
//
//    // State machine
//    int oscState = 0;
//    /*
//      0 = wait +peak
//      1 = wait zero cross
//      2 = wait -peak
//      3 = wait next +peak (full oscillation)
//    */
//
//    // UI
//    EditText lengthInput;
//    TextView output;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_main);
//
//        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
//        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
//
//        graphView = findViewById(R.id.graphView);
//        lengthInput = findViewById(R.id.lengthInput);
//        output = findViewById(R.id.outputText);
//
//        findViewById(R.id.startBtn).setOnClickListener(v -> startExperiment());
//        findViewById(R.id.stopBtn).setOnClickListener(v -> stopExperiment());
//    }
//
//    void startExperiment() {
//        running = true;
//
//        angle = 6.0;
//        lastAngle = angle;
//        lastTimestamp = 0;
//        gyroBias = 0;
//
//        oscState = 0;
//        oscillations = 0;
//        firstPeakTime = 0;
//        lastPeakTime = 0;
//
//        experimentStartTime = SystemClock.elapsedRealtime();
//
//        output.setText("Running...\nKeep angle < 10°");
//    }
//
//    void stopExperiment() {
//        running = false;
//
//        if (oscillations < 5) {
//            output.setText("Minimum 5 oscillations required");
//            return;
//        }
//
//        // Average period
//        double totalOscillationTime =
//                (lastPeakTime - firstPeakTime) / 1000.0;
//        double T = totalOscillationTime / oscillations;
//
//        // Length
//        double L = getLengthMeters();
//
//        // Gravity (FINAL)
//        double g = (4 * Math.PI * Math.PI * L) / (T * T);
//
//        output.setText(
//                "Experiment Completed\n" +
//                        "Oscillations: " + oscillations +
//                        "\nAverage Period T: " + format(T) + " s" +
//                        "\nLength L: " + format(L) + " m" +
//                        "\n\nFinal g = " + format(g) + " m/s²"
//        );
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        sensorManager.registerListener(this, gyroscope,
//                SensorManager.SENSOR_DELAY_GAME);
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        sensorManager.unregisterListener(this);
//    }
//
//    @Override
//    public void onSensorChanged(SensorEvent event) {
//        if (!running) return;
//
//        // Bias correction
//        gyroBias = (1 - BIAS_ALPHA) * gyroBias + BIAS_ALPHA * event.values[1];
//        double omegaY = event.values[1] - gyroBias;
//
//        if (lastTimestamp != 0) {
//            double dt = (event.timestamp - lastTimestamp) * 1e-9;
//            angle += Math.toDegrees(omegaY * dt);
//        }
//        lastTimestamp = event.timestamp;
//
//        graphView.addPoint(angle);
//
//        long now = SystemClock.elapsedRealtime();
//
//        // ---- STATE MACHINE ----
//        switch (oscState) {
//
//            case 0: // +peak
//                if (lastAngle < angle && angle > ANGLE_THRESHOLD) {
//                    firstPeakTime = now;
//                    lastPeakTime = now;
//                    oscState = 1;
//                }
//                break;
//
//            case 1: // zero crossing
//                if (lastAngle > 0 && angle <= 0) {
//                    oscState = 2;
//                }
//                break;
//
//            case 2: // -peak
//                if (lastAngle > angle && angle < -ANGLE_THRESHOLD) {
//                    oscState = 3;
//                }
//                break;
//
//            case 3: // next +peak → full oscillation
//                if (lastAngle < angle &&
//                        angle > ANGLE_THRESHOLD &&
//                        (now - lastPeakTime) > MIN_PERIOD_MS) {
//
//                    oscillations++;
//                    lastPeakTime = now;
//                    oscState = 1;
//                }
//                break;
//        }
//
//        lastAngle = angle;
//        updateLiveUI(now);
//    }
//
//    void updateLiveUI(long now) {
//        runOnUiThread(() -> {
//            double elapsed =
//                    (now - experimentStartTime) / 1000.0;
//
//            output.setText(
//                    "Running\n" +
//                            "Time: " + format(elapsed) + " s" +
//                            "\nOscillations: " + oscillations +
//                            "\nAngle θ: " + format(angle) + "°"
//            );
//        });
//    }
//
//    double getLengthMeters() {
//        try {
//            return Double.parseDouble(
//                    lengthInput.getText().toString()
//            ) / 100.0;
//        } catch (Exception e) {
//            return 0.5;
//        }
//    }
//
//    String format(double v) {
//        return String.format("%.3f", v);
//    }
//
//    @Override
//    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
//}
package com.example.pendulum;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.ActionBar;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    // Sensors
    SensorManager sensorManager;
    Sensor accelerometer;
    PendulumGraphView graphView;

    boolean running = false;

    // Angle
    double angle = 0.0;
    double lastAngle = 0.0;

    // Low-pass filter variables
    double axFiltered = 0.0;
    double azFiltered = 0.0;
    static final double LPF_ALPHA = 0.9;

    // Detection
    static final double ANGLE_THRESHOLD = 2.0;   // degrees
    static final double MAX_ALLOWED_ANGLE = 10.0; // small-angle condition
    static final long MIN_PERIOD_MS = 1100;      // safer for 50 cm

    // Timing
    long experimentStartTime = 0;
    long firstPeakTime = 0;
    long lastPeakTime = 0;
    int oscillations = 0;

    // State machine
    int oscState = 0;
    /*
        0 = wait +peak
        1 = wait zero cross
        2 = wait -peak
        3 = wait next +peak (count)
     */

    // UI
    EditText lengthInput;
    TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null){
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setDisplayUseLogoEnabled(true);
            actionBar.setLogo(R.drawable.logo);
            actionBar.setTitle("pendulum by GSCV");
        }

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        graphView = findViewById(R.id.graphView);
        lengthInput = findViewById(R.id.lengthInput);
        output = findViewById(R.id.outputText);

        findViewById(R.id.startBtn).setOnClickListener(v -> startExperiment());
        findViewById(R.id.stopBtn).setOnClickListener(v -> stopExperiment());
    }

    void startExperiment() {
        running = true;

        angle = 0;
        lastAngle = 0;

        axFiltered = 0;
        azFiltered = 0;

        oscState = 0;
        oscillations = 0;
        firstPeakTime = 0;
        lastPeakTime = 0;

        experimentStartTime = SystemClock.elapsedRealtime();
        output.setText("Running...\nKeep swing < 10°");
    }

    void stopExperiment() {
        running = false;

        // FIX #3: minimum oscillations
        if (oscillations < 10) {
            output.setText("Minimum 10 oscillations required");
            return;
        }

        double totalTime = (lastPeakTime - firstPeakTime) / 1000.0;
        double avgT = totalTime / oscillations;

        double L = getLengthMeters();
        double T2 = avgT * avgT;
        double g = (4 * Math.PI * Math.PI * L) / T2;

        output.setText(
                "Experiment Completed\n" +
                        "Oscillations: " + oscillations +
                        "\nAverage Period T: " + format(avgT) + " s" +
                        "\nT²: " + format(T2) + " s²" +
                        "\nLength L: " + format(L) + " m" +
                        "\n\nFinal g = " + format(g) + " m/s²"
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_GAME
        );
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!running) return;

        // FIX #1: Low-pass filter
        axFiltered = LPF_ALPHA * axFiltered + (1 - LPF_ALPHA) * event.values[0];
        azFiltered = LPF_ALPHA * azFiltered + (1 - LPF_ALPHA) * event.values[2];

        angle = Math.toDegrees(Math.atan2(axFiltered, azFiltered));

        // FIX #2: enforce small-angle condition
        if (Math.abs(angle) > MAX_ALLOWED_ANGLE) return;

        graphView.addPoint(angle);
        long now = SystemClock.elapsedRealtime();

        // Oscillation detection (unchanged logic)
        switch (oscState) {

            case 0: // +peak
                if (lastAngle < angle && angle > ANGLE_THRESHOLD) {
                    firstPeakTime = now;
                    lastPeakTime = now;
                    oscState = 1;
                }
                break;

            case 1: // zero cross
                if (lastAngle > 0 && angle <= 0) {
                    oscState = 2;
                }
                break;

            case 2: // -peak
                if (lastAngle > angle && angle < -ANGLE_THRESHOLD) {
                    oscState = 3;
                }
                break;

            case 3: // next +peak (full oscillation)
                if (lastAngle < angle &&
                        angle > ANGLE_THRESHOLD &&
                        (now - lastPeakTime) > MIN_PERIOD_MS) {

                    oscillations++;
                    lastPeakTime = now;
                    oscState = 1;
                }
                break;
        }

        lastAngle = angle;
        updateLiveUI(now);
    }

    void updateLiveUI(long now) {
        runOnUiThread(() -> {
            double elapsed = (now - experimentStartTime) / 1000.0;

            output.setText(
                    "Running\n" +
                            "Time: " + format(elapsed) + " s" +
                            "\nOscillations: " + oscillations +
                            "\nAngle θ: " + format(angle) + "°"
            );
        });
    }

    double getLengthMeters() {
        try {
            return Double.parseDouble(lengthInput.getText().toString()) / 100.0;
        } catch (Exception e) {
            return 0.5;
        }
    }

    String format(double v) {
        return String.format("%.3f", v);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}























