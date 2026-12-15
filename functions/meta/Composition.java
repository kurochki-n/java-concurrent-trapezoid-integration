package functions.meta;

import functions.Function;

public class Composition implements Function {
    // f1∘f2 = f1(f2(x))
    private final Function f1;
    private final Function f2;

    public Composition(Function f1, Function f2) {
        this.f1 = f1;
        this.f2 = f2;
    }

    @Override
    public double getLeftDomainBorder() {
        return f2.getLeftDomainBorder();
    }

    @Override
    public double getRightDomainBorder() {
        return f2.getRightDomainBorder();
    }

    @Override
    public double getFunctionValue(double x) {
        return f1.getFunctionValue(f2.getFunctionValue(x));
    }
}
