package com.example.previsaotempo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class QrScannerActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST = 100;
    private Button btnSimular;
    private TextView textInstrucao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        setupViews();
        setupClickListeners();

        // Verifica permissão da câmera
        checkCameraPermission();
    }

    private void setupViews() {
        btnSimular = findViewById(R.id.btnSimular);
        textInstrucao = findViewById(R.id.textInstrucao);
    }

    private void setupClickListeners() {
        // Botão de voltar
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Botão de simular leitura
        btnSimular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                simularLeituraQRCode();
            }
        });
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            // Solicita permissão
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST);
        } else {
            // Permissão já concedida
            inicializarCamera();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permissão concedida
                inicializarCamera();
            } else {
                // Permissão negada
                Toast.makeText(this, "Permissão da câmera negada. Usando modo simulação.",
                        Toast.LENGTH_LONG).show();
                textInstrucao.setText("Modo simulação - Permissão da câmera negada");
            }
        }
    }

    private void inicializarCamera() {
        textInstrucao.setText("Câmera pronta - Aponte para o QR Code");
        Toast.makeText(this, "Câmera inicializada (simulação)", Toast.LENGTH_SHORT).show();
    }

    private void simularLeituraQRCode() {
        // feedback visual
        textInstrucao.setText("Lendo QR Code...");
        btnSimular.setEnabled(false);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent returnIntent = new Intent();
                returnIntent.putExtra("SCANNED_CITY", "Curitiba,PR");
                setResult(RESULT_OK, returnIntent);

                Toast.makeText(QrScannerActivity.this,
                        "Cidade definida: Curitiba, PR", Toast.LENGTH_SHORT).show();

                finish();
            }
        }, 1500);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}