package university.common;

public final class Money {
    private Money() {
    }

    public static long toCentavos(double pesos) {
        return Math.round(pesos * 100.0);
    }

    public static double toPesos(long centavos) {
        return centavos / 100.0;
    }

    public static String format(double pesos) {
        return String.format("PHP %,.2f", pesos);
    }

    public static String formatCentavos(long centavos) {
        return format(toPesos(centavos));
    }
}
