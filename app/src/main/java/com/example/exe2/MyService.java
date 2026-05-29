package com.example.exe2;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class MyService extends Service {
    private static final String TAG = "MyService_Log";
    private static final String CHANNEL_ID = "MyServiceChannel";
    public static final String ACTION_START_FOREGROUND = "START_FOREGROUND";

    private int mCount = 0;
    private boolean isRunning = false;
    private final IBinder mBinder = new LocalBinder();

    // Lớp LocalBinder để trả về thực thể MyService cho client
    public class LocalBinder extends Binder {
        MyService getService() {
            return MyService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service Created");
        startCounting();
    }

    private void startCounting() {
        if (isRunning) return;
        isRunning = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (isRunning) {
                    try {
                        Thread.sleep(1000);
                        mCount++;
                        Log.d(TAG, "Task Progress Count: " + mCount);
                    } catch (InterruptedException e) {
                        Log.e(TAG, "Thread interrupted", e);
                    }
                }
            }
        }).start();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_START_FOREGROUND.equals(intent.getAction())) {
            startForegroundService();
        }
        return START_STICKY;
    }

    private void startForegroundService() {
        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("My Service is Running")
                .setContentText("Counting: " + mCount)
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .build();

        // Android 9.0+ yêu cầu quyền FOREGROUND_SERVICE
        // Android 14+ có thể yêu cầu foregroundServiceType nhưng ở đây làm theo yêu cầu cơ bản
        startForeground(1, notification);
        Log.d(TAG, "Foreground Service Started");
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "My Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "Service Bound");
        return mBinder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.d(TAG, "Service Unbound");
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        Log.d(TAG, "Service Destroyed");
        super.onDestroy();
    }

    // Hàm public để MainActivity gọi lấy số đếm
    public int getCurrentCount() {
        return mCount;
    }
}
