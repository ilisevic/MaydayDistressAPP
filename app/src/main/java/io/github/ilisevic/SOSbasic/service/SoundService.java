package io.github.ilisevic.SOSbasic.service;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import io.github.ilisevic.SOSbasic.MainActivity;
import io.github.ilisevic.SOSbasic.R;

import static io.github.ilisevic.SOSbasic.utils.App.CHANNEL_1_ID;

public class SoundService extends Service {

    private static final String TAG = "SoundService";
    private MediaPlayer mediaPlayer;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        Intent activityIntent = new Intent(this, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                activityIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification =
                new NotificationCompat.Builder(this, CHANNEL_1_ID)
                        .setContentTitle("SOS Audio Signal")
                        .setContentText("Continuously signaling Morse code SOS")
                        .setSmallIcon(R.drawable.audioservice)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setContentIntent(pendingIntent)
                        .setOngoing(true)
                        .build();

        startForeground(1, notification);

        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(
                        this,
                        R.raw.sosmorsecode2
                );

                if (mediaPlayer == null) {
                    Log.e(TAG, "MediaPlayer initialization failed");
                    stopSelf();
                    return START_NOT_STICKY;
                }

                mediaPlayer.setLooping(true);
            }

            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error playing SOS audio", e);
            stopSelf();
            return START_NOT_STICKY;
        }

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        stopForeground(true);

        super.onDestroy();
    }
}