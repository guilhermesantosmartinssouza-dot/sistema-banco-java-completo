package banco.util;

public final class ValidacaoUtil {
    private ValidacaoUtil() {
    }

    public static boolean textoVazio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public static String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

    public static boolean cpfValido(String cpf) {
        String numeros = somenteDigitos(cpf);
        if (numeros.length() != 11 || numeros.chars().distinct().count() == 1) {
            return false;
        }

        int primeiroDigito = calcularDigitoCpf(numeros, 9);
        int segundoDigito = calcularDigitoCpf(numeros, 10);
        return Character.getNumericValue(numeros.charAt(9)) == primeiroDigito
                && Character.getNumericValue(numeros.charAt(10)) == segundoDigito;
    }

    private static int calcularDigitoCpf(String cpf, int tamanho) {
        int soma = 0;
        int peso = tamanho + 1;
        for (int i = 0; i < tamanho; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
