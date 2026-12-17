

import java.io.Serializable;

public class Moeda implements Serializable {
    public String nome;
    public double conversao; // quanto vale 1 unidade da moeda em reais

    public Moeda(String n, double c) {
        nome = n;
        conversao = c;
    }
}
