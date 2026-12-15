package functions;

public class FunctionPointIndexOutOfBoundsException extends IndexOutOfBoundsException {
    // super() — вызов конструктора родительского класса
    // getPoint(index), setPoint(index, point), getPointX(index),
    // setPointX(index, x), getPointY(index), setPointY(index, y),
    // deletePoint(index): index < 0 || index >= pointsCount

    public FunctionPointIndexOutOfBoundsException() {
        super();
    }

    public FunctionPointIndexOutOfBoundsException(String s) {
        super(s);
    }

    public FunctionPointIndexOutOfBoundsException(int index) {
        super("Function point index out of range: " + index);
    }

    public FunctionPointIndexOutOfBoundsException(long index) {
        super("Function point index out of range: " + index);
    }
}
