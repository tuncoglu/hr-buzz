package com.enftc.hrbuzz;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.Arrays;

/**
 * The phone's step detector and accelerometer during a session, read as one second at a time
 * for {@link Gait}: steps taken, and how hard the phone bounced (95th percentile of |a| - g).
 * The step detector needs the activity recognition permission; without it steps read as
 * unknown and {@link Gait} falls back to speed. Application scoped; main thread.
 */
public class MotionSensors implements SensorEventListener {

    private static final String TAG = "HRBuzz";
    /** 50 Hz is plenty for a footfall and cheap; events come in batches of up to a second. */
    private static final int ACCEL_US = 20000;
    private static final int BATCH_US = 1000000;
    private static final int MAX_PER_SECOND = 256;
    private static final float G = SensorManager.GRAVITY_EARTH;

    private static MotionSensors instance;

    public static synchronized MotionSensors get(Context context) {
        if (instance == null) {
            instance = new MotionSensors(context.getApplicationContext());
        }
        return instance;
    }

    /** One second's worth. */
    public static final class Second {
        /** Steps since the last take, or -1 when steps are not counted. */
        public int steps;
        /** 95th and 50th percentile of |a| - g in g, or -1 without accelerometer readings. */
        public double bounce;
        public double bounceMedian;
    }

    private final Context context;
    private final SensorManager sensors;
    private final Sensor stepDetector;
    private final Sensor accel;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean active;
    private boolean stepsOn;
    private int steps;
    private long totalSteps;
    private final float[] mags = new float[MAX_PER_SECOND];
    private int magCount;

    private MotionSensors(Context context) {
        this.context = context;
        sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        stepDetector = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
        accel = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    static boolean canCountSteps(Context c) {
        return c.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)
                == PackageManager.PERMISSION_GRANTED;
    }

    public void start() {
        if (active || sensors == null) {
            return;
        }
        active = true;
        steps = 0;
        totalSteps = 0;
        magCount = 0;
        stepsOn = false;
        if (stepDetector != null && canCountSteps(context)) {
            try {
                stepsOn = sensors.registerListener(this, stepDetector,
                        SensorManager.SENSOR_DELAY_FASTEST, 0, main);
            } catch (SecurityException e) {
                Log.w(TAG, "no activity recognition permission", e);
            }
        }
        if (accel != null) {
            sensors.registerListener(this, accel, ACCEL_US, BATCH_US, main);
        }
        Log.i(TAG, "motion sensors on, steps " + (stepsOn ? "counted" : "not counted"));
    }

    public void stop() {
        if (active) {
            sensors.unregisterListener(this);
            active = false;
        }
    }

    /** Steps counted since {@link #start}, or -1 when steps are not counted. */
    public long totalSteps() {
        return stepsOn ? totalSteps : -1;
    }

    /** What arrived since the last take, and starts the next second. */
    public Second take() {
        Second s = new Second();
        s.steps = stepsOn ? steps : -1;
        if (magCount > 0) {
            Arrays.sort(mags, 0, magCount);
            s.bounce = mags[Math.min(magCount - 1, (int) Math.floor(magCount * 0.95))];
            s.bounceMedian = mags[magCount / 2];
        } else {
            s.bounce = -1;
            s.bounceMedian = -1;
        }
        steps = 0;
        magCount = 0;
        return s;
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        int type = e.sensor.getType();
        if (type == Sensor.TYPE_STEP_DETECTOR) {
            steps++;
            totalSteps++;
        } else if (type == Sensor.TYPE_ACCELEROMETER && magCount < MAX_PER_SECOND) {
            float x = e.values[0];
            float y = e.values[1];
            float z = e.values[2];
            mags[magCount++] = Math.abs((float) Math.sqrt(x * x + y * y + z * z) - G) / G;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
