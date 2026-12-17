

import java.io.Serializable;

public class GuiaTuristico implements Serializable {
    public InfoCapital info_cidade;
    public InfoVoo info_voo;

    public GuiaTuristico(InfoCapital capital, InfoVoo voo) {
        info_cidade = capital;
        info_voo = voo;
    }
}
