package functions;

import java.util.Iterator;

public interface TabulatedFunction extends Function, Cloneable, Iterable<FunctionPoint> {
    // extends Cloneable делает все реализации TabulatedFunction клонируемыми для Object.clone()
    // extends Iterable<FunctionPoint> позволяет последовательно перебирать элементы объекта (в том числе с помощью цикла for-each)

    // метод интерфейса Iterable<T>, который создаёт и возвращает объект-итератор типа Iterator<T>
    Iterator<FunctionPoint> iterator();

    Object clone() throws CloneNotSupportedException;

    int getPointsCount();

    FunctionPoint getPoint(int index) throws FunctionPointIndexOutOfBoundsException;

    void setPoint(int index, FunctionPoint point) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException;

    double getPointX(int index) throws FunctionPointIndexOutOfBoundsException;

    void setPointX(int index, double x) throws FunctionPointIndexOutOfBoundsException, InappropriateFunctionPointException;

    double getPointY(int index) throws FunctionPointIndexOutOfBoundsException;

    void setPointY(int index, double y) throws FunctionPointIndexOutOfBoundsException;

    void deletePoint(int index) throws FunctionPointIndexOutOfBoundsException, IllegalStateException;

    void addPoint(FunctionPoint point) throws InappropriateFunctionPointException;
}