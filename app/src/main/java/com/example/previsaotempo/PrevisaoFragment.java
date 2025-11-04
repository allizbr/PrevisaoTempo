package com.example.previsaotempo;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class PrevisaoFragment extends Fragment {

    private RecyclerView recyclerView;
    private PrevisaoAdapter adapter;
    private List<Previsao> previsaoList;
    private TextView textCidade, textAtualizacao;
    private FloatingActionButton fabScan;

    // VARIÁVEL PARA WOEID DINÂMICO
    private String woeidAtual = "458191"; // Toledo, PR como padrão
    private static final String BASE_URL = "https://api.hgbrasil.com/";

    // HANDLER PARA ATUALIZAÇÃO AUTOMÁTICA
    private Handler handler = new Handler();
    private static final long INTERVALO_ATUALIZACAO = 5 * 60 * 1000; // 5 minutos em milissegundos

    private Runnable runnableAtualizacao = new Runnable() {
        @Override
        public void run() {
            Log.d("PrevisaoFragment", "🔄 Atualização automática iniciada");
            carregarPrevisaoReal();
            handler.postDelayed(this, INTERVALO_ATUALIZACAO);
        }
    };

    // LAUNCHER PARA SCAN DE QR CODE
    private final ActivityResultLauncher<ScanOptions> qrCodeLauncher = registerForActivityResult(
            new ScanContract(),
            result -> {
                if (result.getContents() != null) {
                    String qrContent = result.getContents();
                    Log.d("PrevisaoFragment", "📷 QR Code escaneado: " + qrContent);
                    processarQRCode(qrContent);
                }
            }
    );

    // LAUNCHER PARA PERMISSÃO DA CÂMERA
    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    iniciarScanQRCode();
                } else {
                    Toast.makeText(getContext(), "Permissão da câmera negada", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_previsao, container, false);

        textCidade = view.findViewById(R.id.textCidade);
        textAtualizacao = view.findViewById(R.id.textAtualizacao);

        // INICIALIZAR O FAB
        fabScan = view.findViewById(R.id.fabScan);

        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        previsaoList = new ArrayList<>();
        adapter = new PrevisaoAdapter(previsaoList, getContext());
        recyclerView.setAdapter(adapter);

        // CONFIGURAR CLIQUE DO FAB
        fabScan.setOnClickListener(v -> {
            Log.d("PrevisaoFragment", "🎯 FAB clicado!");
            verificarPermissaoCamera();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("PrevisaoFragment", "📱 Fragment retomado - iniciando atualizações");

        carregarPrevisaoReal();
        handler.postDelayed(runnableAtualizacao, INTERVALO_ATUALIZACAO);
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d("PrevisaoFragment", "⏸️ Fragment pausado - parando atualizações");
        handler.removeCallbacks(runnableAtualizacao);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnableAtualizacao);
    }

    //VERIFICAR PERMISSÃO DA CÂMERA
    private void verificarPermissaoCamera() {
        Log.d("PrevisaoFragment", "🔒 Verificando permissão da câmera");
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            Log.d("PrevisaoFragment", "✅ Permissão da câmera concedida");
            iniciarScanQRCode();
        } else {
            Log.d("PrevisaoFragment", "📝 Solicitando permissão da câmera");
            requestPermissionLauncher.launch(android.Manifest.permission.CAMERA);
        }
    }

    // INICIAR SCAN DE QR CODE ZXING
    private void iniciarScanQRCode() {
        Log.d("PrevisaoFragment", "📷 Iniciando scanner de QR Code com ZXing");
        try {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Aponte para um QR Code com WOEID");
            options.setBeepEnabled(false);
            options.setOrientationLocked(true);
            options.setCaptureActivity(CaptureActivityPortrait.class);

            // ✅ CONFIGURAÇÕES ADICIONAIS
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
            options.setTimeout(30000); // 30 segundos

            qrCodeLauncher.launch(options);
            Log.d("PrevisaoFragment", "✅ Scanner ZXing iniciado com sucesso");

        } catch (Exception e) {
            Log.e("PrevisaoFragment", "❌ Erro ao iniciar scanner ZXing: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(getContext(), "Erro na câmera: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    //PROCESSAR QR CODE ESCANEADO
    private void processarQRCode(String qrContent) {
        try {
            String novoWoeid = qrContent.trim();
            Log.d("PrevisaoFragment", "🔍 Processando QR Code: " + novoWoeid);

            if (novoWoeid.matches("\\d+")) {
                woeidAtual = novoWoeid;
                Toast.makeText(getContext(), "Cidade alterada! Carregando...", Toast.LENGTH_SHORT).show();
                Log.d("PrevisaoFragment", "🏙️ WOEID alterado para: " + woeidAtual);

                carregarPrevisaoReal();
            } else {
                Toast.makeText(getContext(), "QR Code inválido. Use um WOEID numérico.", Toast.LENGTH_LONG).show();
                Log.e("PrevisaoFragment", "❌ QR Code inválido: " + novoWoeid);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Erro ao processar QR Code", Toast.LENGTH_SHORT).show();
            Log.e("PrevisaoFragment", "❌ Erro no QR Code: " + e.getMessage());
        }
    }

    private void carregarPrevisaoReal() {
        textCidade.setText("Atualizando...");
        String horarioCarregando = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"))
                .format(Calendar.getInstance().getTime());
        textAtualizacao.setText("Buscando dados • " + horarioCarregando);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);

        // USAR WOEID DINÂMICO
        Call<WeatherResponse> call = service.getWeather(woeidAtual, "teste");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d("PrevisaoFragment", "✅ API carregada com sucesso! WOEID: " + woeidAtual);
                    processarPrevisaoReal(response.body());
                } else {
                    Log.e("PrevisaoFragment", "❌ Erro na API: " + response.message());
                    carregarPrevisoesSimuladas();
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                Log.e("PrevisaoFragment", "❌ Falha na conexão: " + t.getMessage());
                carregarPrevisoesSimuladas();
            }
        });
    }

    private void processarPrevisaoReal(WeatherResponse weatherResponse) {
        previsaoList.clear();

        if (weatherResponse.getResults() == null) {
            Log.e("PrevisaoFragment", "❌ Resposta da API vazia");
            carregarPrevisoesSimuladas();
            return;
        }

        WeatherResponse.Results results = weatherResponse.getResults();

        //ATUALIZAR CABEÇALHO COM NOME DA CIDADE
        String nomeCidade = results.getCity();
        if (nomeCidade != null && !nomeCidade.isEmpty()) {
            textCidade.setText(nomeCidade);
        } else {
            textCidade.setText("Cidade WOEID: " + woeidAtual);
        }

        // aTUALIZAR HORÁRIO DA ATUALIZAÇÃO
        String horarioAtualizacao = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"))
                .format(Calendar.getInstance().getTime());
        textAtualizacao.setText("Atualizado às " + horarioAtualizacao);

        // PREVISÃO DE HOJE
        previsaoList.add(new Previsao(
                "Hoje • " + getDataAtual(),
                results.getTemp() + "°C",
                formatarDescricao(results.getDescription()),
                "Vento: " + results.getWindSpeedy() + " • Umidade: " + results.getHumidity() + "%"
        ));

        // PREVISÕES FUTURAS
        if (results.getForecast() != null && !results.getForecast().isEmpty()) {
            for (int i = 1; i < Math.min(results.getForecast().size(), 6); i++) {
                WeatherResponse.Forecast previsao = results.getForecast().get(i);

                String dataFormatada = formatarDataAPI(previsao.getDate());
                String diaSemana = capitalizarPrimeiraLetra(previsao.getWeekday());

                previsaoList.add(new Previsao(
                        diaSemana + " • " + dataFormatada,
                        previsao.getMax() + "°C",
                        formatarDescricao(previsao.getDescription()),
                        "Mín: " + previsao.getMin() + "°C • " + traduzirCondicao(previsao.getCondition())
                ));
            }
        }

        adapter.notifyDataSetChanged();
        Log.d("PrevisaoFragment", "✅ " + previsaoList.size() + " previsões carregadas para WOEID: " + woeidAtual);
    }

    private void carregarPrevisoesSimuladas() {
        previsaoList.clear();

        Log.d("PrevisaoFragment", "🔄 Usando dados simulados");

        textCidade.setText("Toledo, PR");
        String horarioAtualizacao = new SimpleDateFormat("HH:mm", new Locale("pt", "BR"))
                .format(Calendar.getInstance().getTime());
        textAtualizacao.setText("Dados simulados • " + horarioAtualizacao);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM", new Locale("pt", "BR"));
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", new Locale("pt", "BR"));

        for (int i = 0; i < 5; i++) {
            String dia = (i == 0) ? "Hoje" : capitalizarPrimeiraLetra(dayFormat.format(calendar.getTime()));
            String data = dateFormat.format(calendar.getTime());

            previsaoList.add(new Previsao(
                    dia + " • " + data,
                    (25 + i) + "°C",
                    i % 2 == 0 ? "Parcialmente nublado" : "Ensolarado",
                    "Vento: " + (10 + i) + " km/h • Umidade: " + (60 + i) + "%"
            ));

            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        adapter.notifyDataSetChanged();
    }

    private String getDataAtual() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM", new Locale("pt", "BR"));
        return dateFormat.format(Calendar.getInstance().getTime());
    }

    private String formatarDataAPI(String data) {
        try {
            String[] partes = data.split("-");
            return partes[2] + "/" + partes[1];
        } catch (Exception e) {
            return data;
        }
    }

    private String formatarDescricao(String descricao) {
        if (descricao == null) return "Indisponível";
        return capitalizarPrimeiraLetra(descricao);
    }

    private String traduzirCondicao(String condicao) {
        if (condicao == null) return "Estável";

        switch (condicao) {
            case "storm": return "Tempestade";
            case "snow": return "Neve";
            case "hail": return "Granizo";
            case "rain": return "Chuva";
            case "fog": return "Neblina";
            case "clear_day": return "Dia limpo";
            case "clear_night": return "Noite limpa";
            case "cloud": return "Nublado";
            case "cloudly_day": return "Parc. nublado";
            case "cloudly_night": return "Noite nublada";
            default: return "Estável";
        }
    }

    private String capitalizarPrimeiraLetra(String texto) {
        if (texto == null || texto.isEmpty()) return texto;
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}