package cl.hardsofttech.util;

import cl.hardsofttech.exception.ValidacionException;

import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dkK]$");

    private Validador() {
    }

    public static String textoObligatorio(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    public static String textoMaximo(String campo, String valor, int maximo) {
        String limpio = textoObligatorio(campo, valor);
        if (limpio.length() > maximo) {
            throw new ValidacionException("El campo '" + campo + "' no puede superar los " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static int enteroEnRango(String campo, int valor, int min, int max) {
        if (valor < min || valor > max) {
            throw new ValidacionException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static int entero(String campo, String texto) {
        String limpio = textoObligatorio(campo, texto);
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un número entero.");
        }
    }

    public static <T> T opcionObligatoria(String campo, T valor) {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar una opción en '" + campo + "'.");
        }
        return valor;
    }

    public static String formato(String campo, String valor, Pattern patron, String ejemplo) {
        String limpio = textoObligatorio(campo, valor);
        if (!patron.matcher(limpio).matches()) {
            throw new ValidacionException("El campo '" + campo + "' no tiene el formato correcto. Ejemplo: " + ejemplo + ".");
        }
        return limpio;
    }
    
    public static String rut(String valor) {
        String limpio = formato("RUT", valor, PATRON_RUT, "12.345.678-5").toUpperCase();
        String cuerpo = limpio.substring(0, limpio.length() - 2).replace(".", "");
        char dvIngresado = limpio.charAt(limpio.length() - 1);
        if (calcularDv(cuerpo) != dvIngresado) {
            throw new ValidacionException("El dígito verificador del RUT no es válido.");
        }
        return limpio;
    }

    public static String telefono(String valor) {
        return formato("Teléfono", valor, Pattern.compile("^\\d{9}$"), "912345678");
    }

    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        return (resto == 10) ? 'K' : (char) ('0' + resto);
    }
}
