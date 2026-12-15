package threads;

import functions.Function;
import functions.Functions;

import java.util.concurrent.CancellationException;

public class Integrator extends Thread {
    private final Task task;
    private final Semaphore semaphore;

    public Integrator(Task task, Semaphore semaphore) {
        this.task = task;
        this.semaphore = semaphore;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < task.getTaskCount(); i++) {
                // isInterrupted() метод класса Thread, который проверяет,
                // поступил ли потоку запрос на прерывание (установлен ли флаг)
                if (isInterrupted()) {
                    return;
                }

                Function function;
                double left;
                double right;
                double step;

                // ждём момента, когда чтение станет допустимым
                semaphore.beginRead();

                try {
                    function = task.getFunction();
                    left = task.getLeftBorder();
                    right = task.getRightBorder();
                    step = task.getStep();
                } finally {
                    // сообщаем о завершении чтения задания
                    semaphore.endRead();
                }

                double result = Functions.integral(function, left, right, step);

                System.out.printf("Result %f %f %f %f%n", left, right, step, result);
            }
        } catch (InterruptedException e) {
            // InterruptedException возникает, когда поток прерывают вызовом interrupt(),
            // а он находится в состоянии ожидания
            // при возникновении InterruptedException флаг прерывания автоматически сбрасывается
            // interrupt() восстанавливает сброшенный флаг прерывания текущего потока
            interrupt();
        } catch (CancellationException e) {
            // CancellationException возникает, когда поток интегратора прерывают во время вычисления интеграла
            // при возникновении CancellationException флаг прерывания уже установлен и не сбрасывается
            return;
        }
    }
}