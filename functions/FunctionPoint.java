package functions;

import java.io.Serializable;

public class FunctionPoint implements Serializable, Cloneable {
    private double x;
    private double y;

    public FunctionPoint(double x, double y) {
        // this — ссылка на текущий объект
        this.x = x;
        this.y = y;
    }

    public FunctionPoint(FunctionPoint point) {
        x = point.x;
        y = point.y;
    }

    public FunctionPoint() {
        x = 0;
        y = 0;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    // метод вызывается неявно при System.out.println(point) и при конкатенации со строкой
    @Override
    public String toString() {
        return "(" + x + "; " + y + ")";
    }

    @Override
    public boolean equals(Object o) {
        // instanceof оператор, который проверяет фактический тип объекта
        // возвращает true, если объект является экземпляром указанного класса,
        // его подкласса или реализует указанный интерфейс
        // для null результат всегда false
        if (o instanceof FunctionPoint) {
            return Double.compare(((FunctionPoint) o).x, x) == 0
                    && Double.compare(((FunctionPoint) o).y, y) == 0;
        }
        return false;
    }

    @Override
    public int hashCode() {
        // берём двоичную запись x и сохраняем её в long
        long xBits = Double.doubleToLongBits(x);
        // берём двоичную запись y и сохраняем её в long
        long yBits = Double.doubleToLongBits(y);

        // при приведении long к int Java оставляет правые 32 бита
        // получаем младшую половину x
        int xLow = (int) xBits;
        // сдвигаем все биты на 32 позиции вправо, чтобы там оказалась левая половина
        // получаем старшую половину x
        int xHigh = (int) (xBits >>> 32);

        // то же самое для y
        int yLow = (int) yBits;
        int yHigh = (int) (yBits >>> 32);

        // выполняем побитовое исключающее ИЛИ (XOR)
        // (сравнивает биты в одной и той же позиции: если они разные, получается 1, если одинаковые, получается 0)
        return xLow ^ xHigh ^ yLow ^ yHigh;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        // super.clone() вызывает реализацию clone() из родительского класса Object
        // поверхностное копирование
        return super.clone();
    }
}