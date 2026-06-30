package banco.util;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public final class MoedaUtil {
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    private MoedaUtil() {
    }

    public static String formatar(double valor) {
        return NumberFormat.getCurrencyInstance(LOCALE_BR).format(valor);
    }

    public static double converter(String valor) {
        if (ValidacaoUtil.textoVazio(valor)) {
            throw new IllegalArgumentException("Informe um valor monetario.");
        }
        String normalizado = valor.trim().replace("R$", "").replace(".", "").replace(",", ".");
        try {
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            try {
                return NumberFormat.getCurrencyInstance(LOCALE_BR).parse(valor).doubleValue();
            } catch (ParseException parseException) {
                throw new IllegalArgumentException("Valor monetario invalido.");
            }
        }
    }
}
