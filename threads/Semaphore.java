package threads;

// одноместный семафор, допускает получение разрешения только одним потоком одновременно
public class Semaphore {
    // synchronized перед методом синхронизирует его выполнение относительно объекта this

    // wait() переводит текущий поток в состояние ожидания и освобождает монитор объекта,
    // позволяя другому потоку войти в синхронизированный метод

    // notifyAll() пробуждает все потоки, ожидающие на мониторе данного объекта,
    // чтобы они повторно проверили условия своего ожидания

    // ready показывает, есть ли в объекте Task новое непрочитанное задание
    private boolean ready = false;

    // ожидает разрешения на запись
    public synchronized void beginWrite() throws InterruptedException {
        while (ready) {
            wait();
        }
    }

    // сообщает о завершении записи
    public synchronized void endWrite() {
        ready = true;
        notifyAll();
    }

    // ожидает разрешения на чтение
    public synchronized void beginRead() throws InterruptedException {
        while (!ready) {
            wait();
        }
    }

    // сообщает о завершении чтения
    public synchronized void endRead() {
        ready = false;
        notifyAll();
    }
}