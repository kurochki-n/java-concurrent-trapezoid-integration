package functions.meta;

import functions.Function;

public class Scale implements Function {
    // растяжение или сжатие графика по X и по Y: ky · f(x / kx)
    private final Function f;
    private final double scaleX;
    private final double scaleY;

    public Scale(Function f, double scaleX, double scaleY) throws IllegalArgumentException {
        if (scaleX == 0) {
            throw new IllegalArgumentException("Нулевой коэффициент масштабирования вдоль оси абсцисс недопустим.");
        }

        this.f = f;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
    }

    @Override
    public double getLeftDomainBorder() {
        double a = f.getLeftDomainBorder() * scaleX;
        double b = f.getRightDomainBorder() * scaleX;
        return Math.min(a, b);
    }

    @Override
    public double getRightDomainBorder() {
        double a = f.getLeftDomainBorder() * scaleX;
        double b = f.getRightDomainBorder() * scaleX;
        return Math.max(a, b);
    }

    @Override
    public double getFunctionValue(double x) {
        return scaleY * f.getFunctionValue(x / scaleX);
    }
}
