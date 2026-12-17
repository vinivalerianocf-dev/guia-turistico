

import java.io.Serializable;

public class Tomada implements Serializable {
    public String tipo;
    public int tensao;

    public Tomada(String t, int v) {
        tipo = t;
        tensao = v;
    }
}
