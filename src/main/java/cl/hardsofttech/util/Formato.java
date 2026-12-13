package cl.hardsofttech.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Formato {

    private static final NumberFormat NUMERO_CL = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    private Formato() {
    }
    
    public static String clp(int monto) {
        return "$" + NUMERO_CL.format(monto);
    }
}
