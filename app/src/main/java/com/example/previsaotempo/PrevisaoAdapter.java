package com.example.previsaotempo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PrevisaoAdapter extends RecyclerView.Adapter<PrevisaoAdapter.PrevisaoViewHolder> {

    private List<Previsao> previsaoList;
    private Context context;

    public PrevisaoAdapter(List<Previsao> previsaoList, Context context) {
        this.previsaoList = previsaoList;
        this.context = context;
    }

    @NonNull
    @Override
    public PrevisaoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_previsao, parent, false);
        return new PrevisaoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrevisaoViewHolder holder, int position) {
        Previsao previsao = previsaoList.get(position);

        holder.textDia.setText(previsao.getDia());
        holder.textTemperatura.setText(previsao.getTemperatura());
        holder.textCondicao.setText(previsao.getCondicao());
        holder.textDetalhes.setText(previsao.getDetalhes());
    }

    @Override
    public int getItemCount() {
        return previsaoList.size();
    }

    static class PrevisaoViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView textDia;
        TextView textTemperatura;
        TextView textCondicao;
        TextView textDetalhes;

        public PrevisaoViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_view);
            textDia = itemView.findViewById(R.id.text_dia);
            textTemperatura = itemView.findViewById(R.id.text_temperatura);
            textCondicao = itemView.findViewById(R.id.text_condicao);
            textDetalhes = itemView.findViewById(R.id.text_detalhes);
        }
    }
}