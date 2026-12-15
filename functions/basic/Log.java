package functions.basic;

import functions.Function;

public class Log implements Function {
    private final double base;

    public Log(double base) throws IllegalArgumentException {
        if (!(base > 0 && base != 1 && base != Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("Некорректное основание логарифма.");
        }
        this.base = base;
    }

    @Override
    public double getLeftDomainBorder() {
        return 0;
    }

    @Override
    public double getRightDomainBorder() {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public double getFunctionValue(double x) {
        // формула перехода к новому основанию log_a(x) = ln(x) / ln(a)
        return Math.log(x) / Math.log(base);
    }
}
