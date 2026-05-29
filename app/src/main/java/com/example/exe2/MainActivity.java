package com.example.exe2;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnBackground, btnForeground, btnBind, btnGetCount;
    private TextView tvServiceStatus, tvCountResult;

    private MyService mService;
    private boolean mBound = false;

    // ServiceConnection để quản lý kết nối với Service
    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            MyService.LocalBinder binder = (MyService.LocalBinder) service;
            mService = binder.getService();
            mBound = true;
            tvServiceStatus.setText("Service Status: Connected");
            btnGetCount.setEnabled(true);
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            mBound = false;
            tvServiceStatus.setText("Service Status: Disconnected");
            btnGetCount.setEnabled(false);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ánh xạ View
        btnBackground = findViewById(R.id.btnBackground);
        btnForeground = findViewById(R.id.btnForeground);
        btnBind = findViewById(R.id.btnBind);
        btnGetCount = findViewById(R.id.btnGetCount);
        tvServiceStatus = findViewById(R.id.tvServiceStatus);
        tvCountResult = findViewById(R.id.tvCountResult);

        // Sự kiện chạy Background Service
        btnBackground.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MyService.class);
                startService(intent);
            }
        });

        // Sự kiện chạy Foreground Service
        btnForeground.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MyService.class);
                intent.setAction(MyService.ACTION_START_FOREGROUND);
                // Với Android 8.0+, startForegroundService được khuyến khích
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    startForegroundService(intent);
                } else {
                    startService(intent);
                }
            }
        });

        // Sự kiện Bind tới Service
        btnBind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MyService.class);
                bindService(intent, connection, Context.BIND_AUTO_CREATE);
            }
        });

        // Sự kiện lấy số đếm hiện tại
        btnGetCount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mBound) {
                    int count = mService.getCurrentCount();
                    tvCountResult.setText("Current Count: " + count);
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Hủy liên kết khi Activity bị hủy
        if (mBound) {
            unbindService(connection);
            mBound = false;
        }
    }
}
