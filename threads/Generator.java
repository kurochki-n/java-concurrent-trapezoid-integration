package threads;

import functions.basic.Log;

public class Generator extends Thread {
    private final Task task;
    private final Semaphore semaphore;

    public Generator(Task task, Semaphore semaphore) {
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

                // ждём момента, когда запись станет допустимой
                semaphore.beginWrite();

                try {
                    // Math.random() возвращает double в промежутке [0;1)
                    // основание задаётся случайно в промежутке (1;10]
                    task.setFunction(new Log(10 - 9 * Math.random()));
                    // левая граница задаётся случайно в промежутке (0;100]
                    task.setLeftBorder(100 * (1 - Math.random()));
                    // правая граница задаётся случайно в промежутке [100;200)
                    task.setRightBorder(100 + 100 * Math.random());
                    // шаг задаётся случайно в промежутке (0;1]
                    task.setStep(1 - Math.random());

                    System.out.printf("Source %f %f %f%n", task.getLeftBorder(), task.getRightBorder(), task.getStep());
                } finally {
                    // сообщаем о завершении записи задания
                    semaphore.endWrite();
                }
            }
        } catch (InterruptedException e) {
            // InterruptedException возникает, когда поток прерывают вызовом interrupt(),
            // а он находится в состоянии ожидания
            // при возникновении InterruptedException флаг прерывания автоматически сбрасывается
            // interrupt() восстанавливает сброшенный флаг прерывания текущего потока
            interrupt();
        }
    }
}