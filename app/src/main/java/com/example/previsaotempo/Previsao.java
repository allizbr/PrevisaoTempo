package com.example.previsaotempo;

public class Previsao {
    private String dia;
    private String temperatura;
    private String condicao;
    private String detalhes;

    public Previsao(String dia, String temperatura, String condicao, String detalhes) {
        this.dia = dia;
        this.temperatura = temperatura;
        this.condicao = condicao;
        this.detalhes = detalhes;
    }

    public String getDia() { return dia; }
    public String getTemperatura() { return temperatura; }
    public String getCondicao() { return condicao; }
    public String getDetalhes() { return detalhes; }

    public void setDia(String dia) { this.dia = dia; }
    public void setTemperatura(String temperatura) { this.temperatura = temperatura; }
    public void setCondicao(String condicao) { this.condicao = condicao; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
}