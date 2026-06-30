package banco.util;

public final class NumeroUtil {
    private NumeroUtil() {
    }

    public static double converterDecimal(String valor) {
        if (ValidacaoUtil.textoVazio(valor)) {
            throw new IllegalArgumentException("Informe um valor numerico.");
        }
        String normalizado = valor.trim().replace("%", "").replace(",", ".");
        try {
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numerico invalido.");
        }
    }
}
