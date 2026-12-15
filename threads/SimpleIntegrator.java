package threads;

import functions.Function;
import functions.Functions;

public class SimpleIntegrator implements Runnable {
    // Runnable это интерфейс, который описывает задачу,
    // предназначенную для выполнения.
    // Класс, реализующий Runnable, обязан переопределить метод run(),
    // внутри которого описываются выполняемые действия.

    private final Task task;

    public SimpleIntegrator(Task task) {
        this.task = task;
    }
    @Override
    public void run() {
        for (int i = 0; i < task.getTaskCount(); i++) {
            Function f;
            double left;
            double right;
            double step;

            // synchronized (task) это блок синхронизации, который позволяет только одному
            // потоку одновременно выполнять код, защищённый монитором объекта task
            synchronized (task) {
                f = task.getFunction();
                left = task.getLeftBorder();
                right = task.getRightBorder();
                step = task.getStep();
            }

            double result = Functions.integral(f, left, right, step);

            System.out.printf("Result %f %f %f %f%n", left, right, step, result);
        }
    }
}
