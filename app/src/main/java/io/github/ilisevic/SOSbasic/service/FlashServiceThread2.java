package io.github.ilisevic.SOSbasic.service;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.os.IBinder;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import android.util.Log;
import android.widget.Toast;

//import static io.github.ilisevic.SOSbasic.AppFlash.CHANNEL_FLASH_ID;
import io.github.ilisevic.SOSbasic.MainActivity;
import io.github.ilisevic.SOSbasic.fragment.FragmentSoundService;
import io.github.ilisevic.SOSbasic.R;

import static io.github.ilisevic.SOSbasic.utils.App.CHANNEL_2_ID;

public class FlashServiceThread2 extends Service {
    private CameraManager mCameraManager;
    private String mCameraId;
    private NotificationManagerCompat notificationManager;
    public volatile boolean flashRunning = true;
    volatile private Thread thread;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String input = intent.getStringExtra("inputExtra");

        Intent notificationIntent = new Intent(getBaseContext(), FragmentSoundService.class);

        notificationManager = NotificationManagerCompat.from(getBaseContext());


        mCameraManager = (CameraManager) getBaseContext().getSystemService(Context.CAMERA_SERVICE);


        try {
            mCameraId = mCameraManager.getCameraIdList()[0];
        } catch (CameraAccessException e) {
            e.printStackTrace();
            Log.e("Nema Flash", "Nema fleš");
        }


        // Start the foreground notification before the worker thread.
        //////
        /// Dodano 30.8.2019
        Intent activityIntent = new Intent(this, MainActivity.class);
        //PendingIntent contentntent = PendingIntent.getActivity(this, 0, activityIntent, 0);
        PendingIntent.getActivity(
                this,
                0,
                activityIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, activityIntent, PendingIntent.FLAG_IMMUTABLE);

        //////
        Notification notification = new NotificationCompat.Builder(getBaseContext(), CHANNEL_2_ID)
                .setContentTitle("Continuously signaling Morse code SOS LIGHT signal")
                .setContentText(input)
                .setSmallIcon(R.drawable.sosbeacon1)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

                //dodano 30.8.2019
                .setContentIntent(pendingIntent)
                //
                .build();
        //promjenjeno 30.8.2019 TODO provjeriti kada startForegroun a kada NotificationCompatManager()
        // notificationManager.notify(2, notification);
        startForeground(2, notification);

        flashRunning = true;
        thread = new Thread(new RunnableFlash(), "SOS-Flash-Thread");
        thread.start();

        return START_NOT_STICKY;
    }


    /** Called when the user removes the app task from Recent Apps. */
    @Override
    public void onTaskRemoved(Intent rootIntent) {
        stopFlash();
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }

    private void stopFlash() {
        flashRunning = false;

        Thread worker = thread;
        if (worker != null) {
            worker.interrupt();
        }

        // Turn the torch off immediately; do not rely on the worker reaching
        // the end of its blink loop.
        try {
            if (mCameraManager != null && mCameraId != null
                    && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mCameraManager.setTorchMode(mCameraId, false);
            }
        } catch (CameraAccessException | RuntimeException e) {
            Log.e("FlashService", "Unable to turn off torch while stopping", e);
        }
    }

    @Override
    public void onDestroy() {
        stopFlash();
        super.onDestroy();
    }


    ///TODO odavde nastaviti: napraviti loop u threadu
    private synchronized void blinkFlash() throws CameraAccessException {
        mCameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        String blinkString = "1110001111111000111000000000000";
        long blinkDelay = 100; // Delay u milisekundama


        while (flashRunning) {

            ///
            for (int i = 0; i < blinkString.length(); i++) {
                if (!flashRunning) {

                    thread.interrupt();
                    break;
                }//ako je TRUE dio ispod otpada, ako je FALSE, ide dalje
                try {
                    Thread.sleep(blinkDelay);
                } catch (InterruptedException e) {
                    // A stop request interrupts sleep. Exit the loop immediately.
                    Thread.currentThread().interrupt();
                    flashRunning = false;
                    break;
                }
                if (!flashRunning) {
                    break;
                }
                if (blinkString.charAt(i) == '1') {

                    try {


                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && flashRunning) {
                            mCameraManager.setTorchMode(mCameraId, true);
                        }

                    } catch (Exception e) {


                        Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            mCameraManager.setTorchMode(mCameraId, false);
                        }
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();

                    }

                }


            }


        }

        try {
            String cameraId = mCameraManager.getCameraIdList()[0];
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mCameraManager.setTorchMode(mCameraId, false);
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();

        }


        //////

    }

    class RunnableFlash implements Runnable {

        @Override
        public void run() {
            //    if (flashRunning) return;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                //switchFlashligtOn();

                try {
                    blinkFlash();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

}