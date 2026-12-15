package threads;

import functions.Function;
import functions.basic.Log;

public class SimpleGenerator implements Runnable {
    // Runnable это интерфейс, который описывает задачу,
    // предназначенную для выполнения.
    // Класс, реализующий Runnable, обязан переопределить метод run(),
    // внутри которого описываются выполняемые действия.

    private final Task task;

    public SimpleGenerator(Task task) {
        this.task = task;
    }

    @Override
    public void run() {
        for (int i = 0; i < task.getTaskCount(); i++) {
            // Math.random() возвращает double в промежутке [0;1)
            // основание задаётся случайно в промежутке (1;10]
            Function f = new Log(10 - 9 * Math.random());
            // левая граница задаётся случайно в промежутке (0;100]
            double leftBorder = 100 * (1 - Math.random());
            // правая граница задаётся случайно в промежутке [100;200)
            double rightBorder = 100 + 100 * Math.random();
            // шаг задаётся случайно в промежутке (0;1]
            double step = 1 - Math.random();

            // synchronized (task) это блок синхронизации, который позволяет только одному
            // потоку одновременно выполнять код, защищённый монитором объекта task
            synchronized (task) {
                task.setFunction(f);
                task.setLeftBorder(leftBorder);
                task.setRightBorder(rightBorder);
                task.setStep(step);
            }

            System.out.printf("Source %f %f %f%n", task.getLeftBorder(), task.getRightBorder(), task.getStep());
        }
    }
}
