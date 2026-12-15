package functions;

import java.io.*;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class LinkedListTabulatedFunction implements TabulatedFunction, Externalizable {
    private final FunctionNode head = new FunctionNode();
    private FunctionNode lastVisitedNode = head;
    private int lastVisitedIndex = -1;
    private int pointsCount = 0;

    @Override
    public Iterator<FunctionPoint> iterator() {
        // возвращаем анонимный класс
        return new Iterator<FunctionPoint>() {
            private FunctionNode currentNode = head.nextNode;

            @Override
            public boolean hasNext() {
                return currentNode != head;
            }

            @Override
            public FunctionPoint next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                FunctionPoint point = new FunctionPoint(currentNode.point);
                currentNode = currentNode.nextNode;

                return point;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    // static позволяет создать объект фабрики без предварительного создания объекта табулированной функции
    public static class LinkedListTabulatedFunctionFactory implements TabulatedFunctionFactory {

        @Override
        public TabulatedFunction createTabulatedFunction(double leftX, double rightX, int pointsCount) {
            return new LinkedListTabulatedFunction(leftX, rightX, pointsCount);
        }

        @Override
        public TabulatedFunction createTabulatedFunction(double leftX, double rightX, double[] values) {
            return new LinkedListTabulatedFunction(leftX, rightX, values);
        }

        @Override
        public TabulatedFunction createTabulatedFunction(FunctionPoint[] points) {
            return new LinkedListTabulatedFunction(points);
        }
    }

    // ===== Способ 2: Externalizable =====
    // конструктор без параметров обязателен для Externalizable:
    // при чтении Java создаёт пустой список через него, а затем вызывает readExternal
    public LinkedListTabulatedFunction() {
    }

    // writeExternal записывает данные объекта в поток
    // автоматически вызывается при out.writeObject(функция)
    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
        out.writeInt(pointsCount);
        // обходим список от первого элемента до головы
        FunctionNode currentNode = head.nextNode;
        while (currentNode != head) {
            out.writeDouble(currentNode.point.getX());
            out.writeDouble(currentNode.point.getY());
            currentNode = currentNode.nextNode;
        }
    }

    // readExternal читает данные из потока и заполняет ими объект
    // автоматически вызывается при in.readObject(), сразу после создания пустого объекта через конструктор без параметров
    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
        int count = in.readInt();
        for (int i = 0; i < count; i++) {
            // addNodeToTail сам увеличивает pointsCount
            FunctionNode newNode = addNodeToTail();
            newNode.point.setX(in.readDouble());
            newNode.point.setY(in.readDouble());
        }
    }
    // ===== конец способа 2 =====

    private static class FunctionNode {
        FunctionPoint point;
        FunctionNode prevNode;
        FunctionNode nextNode;

        FunctionNode() {
            point = null;
            prevNode = this;
            nextNode = this;
        }

        FunctionNode(FunctionPoint p, FunctionNode prev, FunctionNode next) {
            point = new FunctionPoint(p);
            prevNode = prev;
            prevNode.nextNode = this;
            nextNode = next;
            nextNode.prevNode = this;
        }
    }

    private FunctionNode getNodeByIndex(int index) {
        // расстояния до нужного элемента от трёх возможных стартов
        int fromHeadForward = index + 1; // от головы вперёд
        int fromHeadBackward = pointsCount - index; // от головы назад
        int fromLastVisited = Math.abs(index - lastVisitedIndex); // от последнего посещённого

        // сначала берём от головы вперёд
        FunctionNode currentNode = head;
        int currentIndex = -1; // голова перед нулевым элементом
        int bestDistance = fromHeadForward;

        // проверяем от головы назад
        if (fromHeadBackward < bestDistance) {
            currentIndex = pointsCount; // голова после последнего элемента
            bestDistance = fromHeadBackward;
        }

        // проверяем от последнего посещённого
        if (fromLastVisited < bestDistance) {
            currentNode = lastVisitedNode;
            currentIndex = lastVisitedIndex;
        }

        // двигаемся к нужному индексу
        while (currentIndex != index) {
            if (currentIndex < index) { // если индекс спереди
                currentNode = currentNode.nextNode; // двигаемся вперёд
                currentIndex++;
            } else {
                currentNode = currentNode.prevNode; // иначе двигаемся назад
                currentIndex--;
            }
        }

        // обновляем последний посещённый
        lastVisitedNode = currentNode;
        lastVisitedIndex = currentIndex;

        return currentNode;
    }

    private FunctionNode addNodeToTail() {
        pointsCount++;
        return new FunctionNode(new FunctionPoint(), head.prevNode, head);
    }

    private FunctionNode addNodeByIndex(int index) {
        if (index == pointsCount) {
            return addNodeToTail();
        }

        FunctionNode currentNode = getNodeByIndex(index);
        FunctionNode newNode = new FunctionNode(new FunctionPoint(), currentNode.prevNode, currentNode);
        pointsCount++;
        lastVisitedNode = newNode;
        lastVisitedIndex = index;

        return newNode;
    }

    private FunctionNode deleteNodeByIndex(int index) {
        FunctionNode deletedNode = getNodeByIndex(index);
        deletedNode.prevNode.nextNode = deletedNode.nextNode;
        deletedNode.nextNode.prevNode = deletedNode.prevNode;
        pointsCount--;
        lastVisitedNode = deletedNode.prevNode;
        lastVisitedIndex = index - 1;

        return deletedNode;
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, int pointsCount) throws IllegalArgumentException {
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница области определения больше или равна правой.");
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        for (int i = 0; i < pointsCount - 1; i++) {
            FunctionNode newNode = addNodeToTail();
            // (rightX - leftX) / (pointsCount - 1) — шаг, с которым распределены х
            newNode.point.setX(leftX + i * (rightX - leftX) / (pointsCount - 1));
            newNode.point.setY(0);
        }
        FunctionNode lastNode = addNodeToTail();
        lastNode.point.setX(rightX);
        lastNode.point.setY(0);
    }

    public LinkedListTabulatedFunction(double leftX, double rightX, double[] values) throws IllegalArgumentException {
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница области определения больше или равна правой.");
        }
        if (values.length < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        for (int i = 0; i < values.length - 1; i++) {
            FunctionNode newNode = addNodeToTail();
            // (rightX - leftX) / (values.length - 1) — шаг, с которым распределены х
            newNode.point.setX(leftX + i * (rightX - leftX) / (values.length - 1));
            newNode.point.setY(values[i]);
        }
        FunctionNode lastNode = addNodeToTail();
        lastNode.point.setX(rightX);
        lastNode.point.setY(values[values.length - 1]);
    }

    public LinkedListTabulatedFunction(FunctionPoint[] points) throws IllegalArgumentException {
        if (points.length < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        for (int i = 0; i < points.length - 1; i++) {
            if (points[i].getX() >= points[i + 1].getX()) {
                throw new IllegalArgumentException("Точки в массиве не упорядочены по значению абсциссы.");
            }
            FunctionNode newNode = addNodeToTail();
            newNode.point.setX(points[i].getX());
            newNode.point.setY(points[i].getY());
        }
        FunctionNode lastNode = addNodeToTail();
        lastNode.point.setX(points[points.length - 1].getX());
        lastNode.point.setY(points[points.length - 1].getY());
    }

    @Override
    public double getLeftDomainBorder() {
        return head.nextNode.point.getX();
    }

    @Override
    public double getRightDomainBorder() {
        return head.prevNode.point.getX();
    }

    @Override
    public double getFunctionValue(double x) {
        if (x < getLeftDomainBorder() || x > getRightDomainBorder()) {
            // точка не входит в область определения
            return Double.NaN;
        }

        FunctionNode currentNode = head.nextNode;
        for (int i = 0; i < pointsCount - 1; i++) {
            if (x >= currentNode.point.getX() && x <= currentNode.nextNode.point.getX()) {
                // если точка находится между двумя точками из области определения

                // левая точка
                double x1 = currentNode.point.getX();
                double y1 = currentNode.point.getY();

                // правая точка
                double x2 = currentNode.nextNode.point.getX();
                double y2 = currentNode.nextNode.point.getY();

                // применяем линейную интерполяцию: функция между точками считается прямой
                return y1 + (x - x1) * (y2 - y1) / (x2 - x1);
            }
            currentNode = currentNode.nextNode;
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
        return new FunctionPoint(getNodeByIndex(index).point);
    }

    private boolean isInvalidX(FunctionNode currentNode, double x) {
        // проверяет, лежит ли координата x задаваемой точки вне
        // интервала, определяемого значениями соседних точек
        // табулированной функции
        boolean left = currentNode.prevNode != head && x <= currentNode.prevNode.point.getX();
        boolean right = currentNode.nextNode != head && x >= currentNode.nextNode.point.getX();
        return left || right;
    }

    @Override
    public void setPoint(int index, FunctionPoint point) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        // выполняем замену точки, если координата x задаваемой точки лежит внутри
        // интервала, определяемого значениями соседних точек табулированной функции
        FunctionNode currentNode = getNodeByIndex(index);
        if (isInvalidX(currentNode, point.getX())) {
            throw new InappropriateFunctionPointException("Координата X задаваемой точки лежит вне интервала, определяемого значениями соседних точек табулированной функции.");
        }
        // сохраняем копию точки для обеспечения инкапсуляции
        currentNode.point = new FunctionPoint(point);
    }

    @Override
    public double getPointX(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        return getNodeByIndex(index).point.getX();
    }

    @Override
    public void setPointX(int index, double x) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        // выполняем замену точки, если координата x задаваемой точки лежит внутри
        // интервала, определяемого значениями соседних точек табулированной функции
        FunctionNode currentNode = getNodeByIndex(index);
        if (isInvalidX(currentNode, x)) {
            throw new InappropriateFunctionPointException("Координата X задаваемой точки лежит вне интервала, определяемого значениями соседних точек табулированной функции.");
        }
        currentNode.point.setX(x);
    }

    @Override
    public double getPointY(int index) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        return getNodeByIndex(index).point.getY();
    }

    @Override
    public void setPointY(int index, double y) throws FunctionPointIndexOutOfBoundsException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        getNodeByIndex(index).point.setY(y);
    }

    @Override
    public void deletePoint(int index) throws FunctionPointIndexOutOfBoundsException, IllegalStateException {
        if (index < 0 || index >= pointsCount) {
            throw new FunctionPointIndexOutOfBoundsException(index);
        }
        if (pointsCount < 3) {
            throw new IllegalStateException("Количество точек в наборе менее трёх.");
        }
        deleteNodeByIndex(index);
    }

    @Override
    public void addPoint(FunctionPoint point) throws InappropriateFunctionPointException {
        FunctionNode currentNode = head.nextNode;

        // ищем первый элемент, у которого x не меньше x новой точки
        // (или доходим до головы, если новая точка правее всех)
        while (currentNode != head && currentNode.point.getX() < point.getX()) {
            currentNode = currentNode.nextNode;
        }

        // не добавляем точку, если точка с таким x уже есть
        // (сначала проверяем, что это не голова: у неё point == null)
        if (currentNode != head && Double.compare(currentNode.point.getX(), point.getX()) == 0) {
            throw new InappropriateFunctionPointException("В наборе точек функции есть точка, абсцисса которой совпадает с абсциссой добавляемой точки.");
        }

        // вставляем новый элемент перед найденным
        // (конструктор FunctionNode сам делает копию точки и связывает соседей)
        new FunctionNode(point, currentNode.prevNode, currentNode);
        pointsCount++;

        // вставка могла сдвинуть номер последнего посещённого элемента, поэтому сбрасываем
        lastVisitedNode = head;
        lastVisitedIndex = -1;
    }

    @Override
    public String toString() {
        // StringBuilder класс, предназначенный для создания и изменения строк
        StringBuilder str = new StringBuilder("{");
        FunctionNode currentNode = head.nextNode;

        while (currentNode != head.prevNode) {
            str.append(currentNode.point.toString()).append(", ");
            currentNode = currentNode.nextNode;
        }
        str.append(currentNode.point.toString()).append("}");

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

        FunctionNode currentNode = head.nextNode;
        if (o instanceof LinkedListTabulatedFunction) {
            FunctionNode currentONode = ((LinkedListTabulatedFunction) o).head.nextNode;
            while (currentNode != head) {
                if (!(currentONode.point.equals(currentNode.point))) {
                    return false;
                }
                currentNode = currentNode.nextNode;
                currentONode = currentONode.nextNode;
            }
        } else {
            for (int i = 0; i < pointsCount; i++) {
                if (!((TabulatedFunction) o).getPoint(i).equals(currentNode.point)) {
                    return false;
                }
                currentNode = currentNode.nextNode;
            }
        }

        return true;
    }

    @Override
    public int hashCode() {
        int hashCode = pointsCount;
        FunctionNode currentNode = head.nextNode;

        while (currentNode != head) {
            // выполняем побитовое исключающее ИЛИ (XOR)
            // (сравнивает биты в одной и той же позиции: если они разные, получается 1, если одинаковые, получается 0)
            hashCode ^= currentNode.point.hashCode();
            currentNode = currentNode.nextNode;
        }

        return hashCode;
    }

    @Override
    public Object clone() {
        // глубокое клонирование путём создания нового двусвязного списка

        // создаём пустой список
        LinkedListTabulatedFunction copy = new LinkedListTabulatedFunction();

        FunctionNode currentNode = head.nextNode;
        FunctionNode copyPreviousNode = copy.head;

        // заполняем список копиями узлов и точек
        while (currentNode != head) {
            copyPreviousNode = new FunctionNode(currentNode.point, copyPreviousNode, copy.head);
            currentNode = currentNode.nextNode;
        }

        copy.pointsCount = pointsCount;

        return copy;
    }
}
