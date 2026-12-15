package com.mu.telephonyapi;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_PERMISSIONS = 100;

    TextView txt;
    EditText edt;
    Button btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txt = findViewById(R.id.txt);
        edt = findViewById(R.id.editText);
        btn = findViewById(R.id.button);

        // Ask for the phone permissions at runtime (needed on Android 6.0+)
        if (!hasPermission(Manifest.permission.READ_PHONE_STATE)
                || !hasPermission(Manifest.permission.CALL_PHONE)) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE,
                            Manifest.permission.CALL_PHONE},
                    REQ_PERMISSIONS);
        }

        showTelephonyInfo();

        btn.setOnClickListener(v -> {
            String number = edt.getText().toString().trim();
            if (number.isEmpty()) {
                Toast.makeText(this, "Please enter a number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!hasPermission(Manifest.permission.CALL_PHONE)) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CALL_PHONE}, REQ_PERMISSIONS);
                return;
            }
            // This is an Implicit Intent
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:+91" + number));
            startActivity(intent);
        });
    }

    private boolean hasPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** Reads device / network details using TelephonyManager and shows them in the TextView. */
    private void showTelephonyInfo() {
        if (!hasPermission(Manifest.permission.READ_PHONE_STATE)) {
            txt.setText("Phone permission required");
            return;
        }

        TelephonyManager telephonyManager =
                (TelephonyManager) getSystemService(TELEPHONY_SERVICE);

        try {
            String deviceSoftwareVersion = telephonyManager.getDeviceSoftwareVersion();
            String networkOperator = telephonyManager.getNetworkOperator();
            String carrier = telephonyManager.getNetworkOperatorName();

            String net = "unknown";
            int netType = telephonyManager.getNetworkType();
            switch (netType) {
                case TelephonyManager.NETWORK_TYPE_GPRS:
                case TelephonyManager.NETWORK_TYPE_EDGE:
                case TelephonyManager.NETWORK_TYPE_GSM:
                    net = "2g";
                    break;
                case TelephonyManager.NETWORK_TYPE_HSDPA:
                case TelephonyManager.NETWORK_TYPE_HSPA:
                case TelephonyManager.NETWORK_TYPE_HSPAP:
                case TelephonyManager.NETWORK_TYPE_HSUPA:
                    net = "3g";
                    break;
                case TelephonyManager.NETWORK_TYPE_LTE:
                    net = "4g";
                    break;
                case TelephonyManager.NETWORK_TYPE_NR:
                    net = "5g";
                    break;
            }

            // Example output -> 27:405857:JIO:5g
            txt.setText(deviceSoftwareVersion + ":" + networkOperator + ":" + carrier + ":" + net);
        } catch (SecurityException e) {
            txt.setText("Phone permission required");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            showTelephonyInfo();
        }
    }
}
