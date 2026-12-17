

import java.io.Serializable;

public class InfoCapital implements Serializable {
    public String nome;
    public String pais;
    public String idioma;
    public Moeda moeda;
    public String[] atracoes;
    public double fuso;       // UTC; pode ser fracionario (ex.: 5.5 = UTC+5:30)
    public Tomada tomada;
    public double lat;        // latitude real, de -90 a 90
    public double lon;        // longitude real, de -180 a 180

    public InfoCapital(String nome, String pais, String idioma, Moeda moeda, String[] atracoes,
                       double fuso, Tomada tomada, double lat, double lon) {
        this.nome = nome;
        this.pais = pais;
        this.idioma = idioma;
        this.moeda = moeda;
        this.atracoes = atracoes;
        this.fuso = fuso;
        this.tomada = tomada;
        this.lat = lat;
        this.lon = lon;
    }
}
