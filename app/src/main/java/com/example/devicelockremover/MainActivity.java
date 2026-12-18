package com.example.devicelockremover;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Asumiremos un layout simple abajo

        devicePolicyManager = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        adminComponent = new ComponentName(this, DeviceAdminReceiver.class);

        TextView statusText = findViewById(R.id.tvStatus);
        Button btnActivate = findViewById(R.id.btnActivate);
        Button btnRemove = findViewById(R.id.btnRemove);

        updateStatus(statusText);

        // Botón 1: Activar esta app como Administrador
        btnActivate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Activa para borrar bloqueo");
                startActivityForResult(intent, 1);
            }
        });

        // Botón 2: Borrar el Device Owner
        btnRemove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (devicePolicyManager.isDeviceOwnerPackage(adminComponent.getPackageName())) {
                    devicePolicyManager.removeDeviceOwner(adminComponent.getPackageName());
                    Toast.makeText(MainActivity.this, "Bloqueo eliminado con éxito!", Toast.LENGTH_LONG).show();
                    finish(); // Cierra la app
                } else {
                    Toast.makeText(MainActivity.this, "Primero activa los permisos.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                updateStatus((TextView) findViewById(R.id.tvStatus));
                Toast.makeText(this, "Listo para borrar", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permiso denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateStatus(TextView tv) {
        boolean isOwner = devicePolicyManager.isDeviceOwnerPackage(getPackageName());
        tv.setText(isOwner ? "Estado: ACTIVO (Puedes borrar)" : "Estado: INACTIVO (Activa primero)");
    }
}
