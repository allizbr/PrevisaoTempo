package com.example.previsaotempo;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapaFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private static final String TAG = "MapaFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mapa, container, false);

        Log.d(TAG, "onCreateView: Fragment criado");

        initializeMap();

        return view;
    }

    private void initializeMap() {
        try {
            SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                    .findFragmentById(R.id.map);

            if (mapFragment != null) {
                Log.d(TAG, "initializeMap: MapFragment encontrado, aguardando onMapReady");
                mapFragment.getMapAsync(this);
            } else {
                Log.e(TAG, "initializeMap: MapFragment NÃO encontrado! Verifique o ID no layout");
            }
        } catch (Exception e) {
            Log.e(TAG, "initializeMap: Erro ao inicializar mapa", e);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        Log.d(TAG, "onMapReady: Mapa carregado com sucesso!");

        this.googleMap = googleMap;

        try {
            // Coordenadas de Toledo
            LatLng toledoPR = new LatLng(-24.7136, -53.7431);

            // Adicionar marcador
            googleMap.addMarker(new MarkerOptions()
                    .position(toledoPR)
                    .title("Toledo, Paraná")
                    .snippet("Cidade atual para previsão do tempo"));

            // Mover câmera
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(toledoPR, 12f));

            // Habilitar controles
            googleMap.getUiSettings().setZoomControlsEnabled(true);
            googleMap.getUiSettings().setCompassEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(true);

            // Definir tipo de mapa
            googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

            Log.d(TAG, "onMapReady: Mapa configurado com sucesso!");

        } catch (Exception e) {
            Log.e(TAG, "onMapReady: Erro ao configurar mapa", e);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Fragment retomado");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Fragment pausado");
    }
}