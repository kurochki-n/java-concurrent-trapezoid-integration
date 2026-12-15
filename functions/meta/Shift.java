package functions.meta;

import functions.Function;

public class Shift implements Function {
    // сдвиг графика по X и по Y: f(x − dx) + dy
    private final Function f;
    private final double shiftX;
    private final double shiftY;

    public Shift(Function f, double shiftX, double shiftY) {
        this.f = f;
        this.shiftX = shiftX;
        this.shiftY = shiftY;
    }

    @Override
    public double getLeftDomainBorder() {
        return f.getLeftDomainBorder() + shiftX;
    }

    @Override
    public double getRightDomainBorder() {
        return f.getRightDomainBorder() + shiftX;
    }

    @Override
    public double getFunctionValue(double x) {
        return shiftY + f.getFunctionValue(x - shiftX);
    }
}
