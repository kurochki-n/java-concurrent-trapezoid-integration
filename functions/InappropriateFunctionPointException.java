package functions;

public class InappropriateFunctionPointException extends Exception {
    // super() — вызов конструктора родительского класса
    // setPoint(index, point): x новой точки не лежит строго между x левого и правого соседа
    // setPointX(index, x): x новой точки не лежит строго между x левого и правого соседа
    // addPoint(point): точка с таким x уже есть (сравнение через Double.compare())

    public InappropriateFunctionPointException() {
        super();
    }

    public InappropriateFunctionPointException(String message) {
        super(message);
    }

    public InappropriateFunctionPointException(String message, Throwable cause) {
        super(message, cause);
    }

    public InappropriateFunctionPointException(Throwable cause) {
        super(cause);
    }
}
