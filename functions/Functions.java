package functions;

import functions.meta.*;

import java.util.concurrent.CancellationException;

public class Functions {
    // статическая фабрика

    private Functions() {
        // Приватный конструктор доступен только внутри самого класса,
        // поэтому снаружи объект создать нельзя.
        // Если конструктор не объявить вообще, Java добавит публичный конструктор по умолчанию,
        // и new Functions() будет работать.
    }

    // возвращает значение интеграла функции, вычисленное с помощью метода трапеций
    public static double integral(Function f, double leftBorder, double rightBorder, double step) throws IllegalArgumentException, CancellationException {
        if (leftBorder < f.getLeftDomainBorder() || rightBorder > f.getRightDomainBorder() || leftBorder > rightBorder) {
            throw new IllegalArgumentException("Некорректные границы интегрирования.");
        }

        double result = 0;
        double x = leftBorder;

        while (x < rightBorder) {
            // проверяем, установлен ли флаг прерывания текущего потока
            if (Thread.currentThread().isInterrupted()) {
                // CancellationException означает, что выполнение задачи было отменено
                throw new CancellationException();
            }

            // выбираем правую границу шага
            double next = Math.min(x + step, rightBorder);

            // площадь трапеции текущего участка (полусумма оснований умноженная на высоту)
            result += ((f.getFunctionValue(x) + f.getFunctionValue(next))) / 2 * (next - x);

            x = next;
        }

        return result;
    }

    public static Function shift(Function f, double shiftX, double shiftY) {
        return new Shift(f, shiftX, shiftY);
    }

    public static Function scale(Function f, double scaleX, double scaleY) {
        return new Scale(f, scaleX, scaleY);
    }

    public static Function power(Function f, double power) {
        return new Power(f, power);
    }

    public static Function sum(Function f1, Function f2) {
        return new Sum(f1, f2);
    }

    public static Function mult(Function f1, Function f2) {
        return new Mult(f1, f2);
    }

    public static Function composition(Function f1, Function f2) {
        return new Composition(f1, f2);
    }
}
