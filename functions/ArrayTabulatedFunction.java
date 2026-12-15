package functions;

import java.io.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class ArrayTabulatedFunction implements TabulatedFunction, Serializable {
    private FunctionPoint[] points;
    private int pointsCount;

    @Override
    public Iterator<FunctionPoint> iterator() {
        // возвращаем анонимный класс
        return new Iterator<FunctionPoint>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < pointsCount;
            }

            @Override
            public FunctionPoint next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                return new FunctionPoint(points[index++]);
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    // static позволяет создать объект фабрики без предварительного создания объекта табулированной функции
    public static class ArrayTabulatedFunctionFactory implements TabulatedFunctionFactory {

        @Override
        public TabulatedFunction createTabulatedFunction(double leftX, double rightX, int pointsCount) {
            return new ArrayTabulatedFunction(leftX, rightX, pointsCount);
        }

        @Override
        public TabulatedFunction createTabulatedFunction(double leftX, double rightX, double[] values) {
            return new ArrayTabulatedFunction(leftX, rightX, values);
        }

        @Override
        public TabulatedFunction createTabulatedFunction(FunctionPoint[] points) {
            return new ArrayTabulatedFunction(points);
        }
    }

    public ArrayTabulatedFunction(double leftX, double rightX, int pointsCount) throws IllegalArgumentException {
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница области определения больше или равна правой.");
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        points = new FunctionPoint[pointsCount];
        this.pointsCount = pointsCount;

        for (int i = 0; i < pointsCount - 1; i++) {
            points[i] = new FunctionPoint(leftX + i * (rightX - leftX) / (pointsCount - 1), 0);
            // (rightX - leftX) / (pointsCount - 1) — шаг, с которым распределены х
        }
        points[pointsCount - 1] = new FunctionPoint(rightX, 0);
    }

    public ArrayTabulatedFunction(double leftX, double rightX, double[] values) throws IllegalArgumentException {
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница области определения больше или равна правой.");
        }
        if (values.length < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        points = new FunctionPoint[values.length];
        pointsCount = values.length;

        for (int i = 0; i < values.length - 1; i++) {
            points[i] = new FunctionPoint(leftX + i * (rightX - leftX) / (values.length - 1), values[i]);
            // (rightX - leftX) / (values.length - 1) — шаг, с которым распределены х
        }
        points[values.length - 1] = new FunctionPoint(rightX, values[values.length - 1]);
    }

    public ArrayTabulatedFunction(FunctionPoint[] points) throws IllegalArgumentException {
        if (points.length < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        this.points = new FunctionPoint[points.length];
        pointsCount = points.length;

        for (int i = 0; i < points.length - 1; i++) {
            if (points[i].getX() >= points[i + 1].getX()) {
                throw new IllegalArgumentException("Точки в массиве не упорядочены по значению абсциссы.");
            }
            this.points[i] = new FunctionPoint(points[i]);
        }
        this.points[points.length - 1] = new FunctionPoint(points[points.length - 1]);
    }

    @Override
    public double getLeftDomainBorder() {
        return points[0].getX();
    }

    @Override
    public double getRightDomainBorder() {
        return points[pointsCount - 1].getX();
    }

    @Override
    public double getFunctionValue(double x) {
        if (x < getLeftDomainBorder() || x > getRightDomainBorder()) {
            // точка не входит в область определения
            return Double.NaN;
        }

        for (int i = 0; i < pointsCount - 1; i++) {
            if (x >= points[i].getX() && x <= points[i + 1].getX()) {
                // если точка находится между двумя точками из области определения

                // левая точка
                double x1 = points[i].getX();
                double y1 = points[i].getY();

                // правая точка
                double x2 = points[i + 1].getX();
                double y2 = points[i + 1].getY();

                // применяем линейную интерполяцию: функция между точками считается прямой
                return y1 + (x - x1) * (y2 - y1) / (x2 - x1);
            }
        }

        return Double.NaN;
    }

    @Override
    public int getPointsCount() {
        return pointsCount;
    }

    @Override
    public FunctionPoint getPoint(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        // возвращаем копию точки для обеспечения инкапсуляции
        return new FunctionPoint(points[index]);
    }

    private boolean isInvalidX(int index, double x) {
        // проверяет, лежит ли координата x задаваемой точки вне
        // интервала, определяемого значениями соседних точек
        // табулированной функции
        if (index == 0) {
            return (x >= points[1].getX());
        } else if (index == pointsCount - 1) {
            return (x <= points[pointsCount - 2].getX());
        } else {
            return (x <= points[index - 1].getX()) || (x >= points[index + 1].getX());
        }
    }

    @Override
    public void setPoint(int index, FunctionPoint point) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        // выполняем замену точки, если координата x задаваемой точки лежит внутри
        // интервала, определяемого значениями соседних точек табулированной функции
        if (isInvalidX(index, point.getX())) {
            throw new InappropriateFunctionPointException("Координата X задаваемой точки лежит вне интервала, определяемого значениями соседних точек табулированной функции.");
        }
        // сохраняем копию точки для обеспечения инкапсуляции
        points[index] = new FunctionPoint(point);
    }

    @Override
    public double getPointX(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        return points[index].getX();
    }

    @Override
    public void setPointX(int index, double x) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        // выполняем замену точки, если координата x задаваемой точки лежит внутри
        // интервала, определяемого значениями соседних точек табулированной функции
        if (isInvalidX(index, x)) {
            throw new InappropriateFunctionPointException("Координата X задаваемой точки лежит вне интервала, определяемого значениями соседних точек табулированной функции.");
        }
        points[index].setX(x);
    }

    @Override
    public double getPointY(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        return points[index].getY();
    }

    @Override
    public void setPointY(int index, double y) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        points[index].setY(y);
    }

    @Override
    public void deletePoint(int index) throws FunctionPointIndexOutOfBoundsException, IllegalStateException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        if (pointsCount < 3) {
            throw new IllegalStateException("Количество точек в наборе менее трёх.");
        }
        // все элементы после удаляемого сдвигаем на одну позицию влево с помощью копирования
        System.arraycopy(points, index + 1, points, index, pointsCount - index - 1);
        pointsCount--;
        points[pointsCount] = null;
    }

    @Override
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        int insertIndex = 0;

        // ищем позицию для вставки новой точки
        while (insertIndex < pointsCount && points[insertIndex].getX() < point.getX()) {
            insertIndex++;
        }

        // не добавляем точку, если точка с таким x уже есть
        if (insertIndex < pointsCount && Double.compare(points[insertIndex].getX(), point.getX()) == 0) {
            throw new InappropriateFunctionPointException("В наборе точек функции есть точка, абсцисса которой совпадает с абсциссой добавляемой точки.");
        }

        // если в массиве нет свободного места
        if (pointsCount == points.length) {
            int newLength = points.length * 2;

            // создаем новый массив с удвоенной длиной
            FunctionPoint[] newPoints = new FunctionPoint[newLength];
            // копируем старые элементы массива
            System.arraycopy(points, 0, newPoints, 0, pointsCount);
            points = newPoints;
        }

        // сдвигаем все элементы после вставляемого вправо
        System.arraycopy(points, insertIndex, points, insertIndex + 1, pointsCount - insertIndex);
        // вставляем новый элемент
        points[insertIndex] = new FunctionPoint(point);
        pointsCount++;
    }

    @Override
    public String toString() {
        // StringBuilder класс, предназначенный для создания и изменения строк
        StringBuilder str = new StringBuilder("{");
        for (int i = 0; i < pointsCount - 1; i++) {
            str.append(points[i].toString()).append(", ");
        }
        str.append(points[pointsCount - 1].toString()).append("}");
        return str.toString();
    }

    @Override
    public boolean equals(Object o) {
        // instanceof оператор, который проверяет фактический тип объекта
        // возвращает true, если объект является экземпляром указанного класса,
        // его подкласса или реализует указанный интерфейс
        // для null результат всегда false

        if (!(o instanceof TabulatedFunction)) {
            return false;
        }

        if (((TabulatedFunction) o).getPointsCount() != pointsCount) {
            return false;
        }

        if (o instanceof ArrayTabulatedFunction) {
            for (int i = 0; i < pointsCount; i++) {
                if (!((ArrayTabulatedFunction) o).points[i].equals(points[i])) {
                    return false;
                }
            }
        } else {
            for (int i = 0; i < pointsCount; i++) {
                if (!((TabulatedFunction) o).getPoint(i).equals(points[i])) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public int hashCode() {
        int hashCode = pointsCount;
        for (int i = 0; i < pointsCount; i++) {
            // выполняем побитовое исключающее ИЛИ (XOR)
            // (сравнивает биты в одной и той же позиции: если они разные, получается 1, если одинаковые, получается 0)
            hashCode ^= points[i].hashCode();
        }
        return hashCode;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        // глубокое копирование

        // копируем значение полей
        ArrayTabulatedFunction copy = (ArrayTabulatedFunction) super.clone();
        // копируем массив
        copy.points = points.clone();

        for (int i = 0; i < pointsCount; i++) {
            // копируем каждую точку
            copy.points[i] = (FunctionPoint) points[i].clone();
        }

        return copy;
    }
}