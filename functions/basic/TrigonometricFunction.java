package functions.basic;

import functions.Function;

public abstract class TrigonometricFunction implements Function {
    // абстрактный класс — это класс, объекты которого создавать нельзя
    // служит заготовкой для наследников: задаёт общее поведение, а недостающие части оставляет им

    @Override
    public double getLeftDomainBorder() {
        return Double.NEGATIVE_INFINITY;
    }

    @Override
    public double getRightDomainBorder() {
        return Double.POSITIVE_INFINITY;
    }

    // getFunctionValue реализуют наследники
}
