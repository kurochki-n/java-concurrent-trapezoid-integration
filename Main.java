import functions.Function;
import functions.Functions;
import functions.basic.Exp;
import functions.basic.Log;
import threads.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("ЗАДАНИЕ 1: ПРОВЕРКА МЕТОДА ИНТЕГРИРОВАНИЯ");
        testIntegral();

        System.out.println("\nЗАДАНИЕ 2: ПОСЛЕДОВАТЕЛЬНОЕ ВЫПОЛНЕНИЕ");
        nonThread();

        System.out.println("\nЗАДАНИЕ 3: ПРОСТЫЕ ПОТОКИ (SYNCHRONIZED)");
        simpleThreads();

        System.out.println("\nЗАДАНИЕ 4: СЛОЖНЫЕ ПОТОКИ (SEMAPHORE + INTERRUPT)");
        complicatedThreads();
    }

    public static void testIntegral() {
        Function f = new Exp();

        // e^1 - e^0
        double expected = Math.E - 1;
        double step = 0.1;
        double result;
        double error = Double.POSITIVE_INFINITY;

        // подбираем шаг, чтобы рассчитанное значение отличалось от теоретического в 7 знаке после запятой
        // 1e-7 = 0.0000001
        while (error >= 1e-7) {
            result = Functions.integral(f, 0, 1, step);
            error = Math.abs(result - expected);

            System.out.printf("Шаг: %.10f | Точное значение: %.10f | Результат: %.10f | Ошибка: %.10f%n", step, expected, result, error);

            if (error >= 1e-7) {
                step /= 2;
            }
        }

        System.out.printf("Подобранный шаг: %.10f", step);
        System.out.println();
    }

    // последовательная реализация
    public static void nonThread() {
        Task task = new Task();
        task.setTaskCount(100);

        for (int i = 0; i < task.getTaskCount(); i++) {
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

            double result = Functions.integral(task.getFunction(), task.getLeftBorder(), task.getRightBorder(), task.getStep());

            System.out.printf("Result %f %f %f %f%n", task.getLeftBorder(), task.getRightBorder(), task.getStep(), result);
        }
        System.out.println();
    }

    // реализация с двумя потоками и блоками синхронизации synchronized (task)
    public static void simpleThreads() throws InterruptedException {
        // приоритет потока это параметр, который служит подсказкой планировщику при выборе потока для выполнения
        // однако высокий приоритет не гарантирует, что поток запустится раньше, выполнится быстрее или первым захватит монитор
        simpleThreads(Thread.NORM_PRIORITY, Thread.NORM_PRIORITY);
        simpleThreads(Thread.NORM_PRIORITY, Thread.MAX_PRIORITY);
        simpleThreads(Thread.MAX_PRIORITY, Thread.MIN_PRIORITY);
        simpleThreads(Thread.MIN_PRIORITY, Thread.MAX_PRIORITY);
    }

    private static void simpleThreads(int generatorPriority, int integratorPriority) throws InterruptedException {
        Task task = new Task();
        // инициализируем объект задания перед запуском потоков,
        // чтобы не возникало исключения NullPointerException
        task.setTaskCount(100);
        task.setFunction(new Log(2));
        task.setLeftBorder(1);
        task.setRightBorder(100);
        task.setStep(0.5);

        // Thread это класс, который представляет поток выполнения программы.
        // Поток это отдельная последовательность выполняемых инструкций.
        // Благодаря потокам, программа может выполнять несколько задач одновременно или конкурентно.

        // поток, который формирует набор заданий для интегрирования
        Thread generator = new Thread(new SimpleGenerator(task));
        // поток, который вычисляет значения интегралов функций
        Thread integrator = new Thread(new SimpleIntegrator(task));

        // задаём приоритеты до запуска потоков
        generator.setPriority(generatorPriority);
        integrator.setPriority(integratorPriority);
        System.out.printf("Запуск простых потоков (Generator: %d, Integrator: %d)%n", generator.getPriority(), integrator.getPriority());

        // метод start() класса Thread запускает новый поток выполнения,
        // в котором Java автоматически вызывает метод run()
        generator.start();
        integrator.start();

        // дожидаемся завершения обоих потоков перед следующим экспериментом
        try {
            // join() не завершает и не приостанавливает поток, у которого он вызван
            // join() приостанавливает текущий поток до завершения указанного
            generator.join();
            integrator.join();
            System.out.println("Простые потоки завершили работу");
        } catch (InterruptedException e) {
            // interrupt() метод класса Thread, который отправляет потоку запрос на прерывание
            // interrupt() не завершает поток принудительно
            generator.interrupt();
            integrator.interrupt();
            throw e;
        }
        System.out.println();
    }

    // реализация с двумя потоками и одноместным семафором
    public static void complicatedThreads() throws InterruptedException {
        complicatedThreads(Thread.NORM_PRIORITY, Thread.NORM_PRIORITY);
        complicatedThreads(Thread.MAX_PRIORITY, Thread.MIN_PRIORITY);
        complicatedThreads(Thread.MIN_PRIORITY, Thread.MAX_PRIORITY);
    }

    private static void complicatedThreads(int generatorPriority, int integratorPriority) throws InterruptedException {
        Task task = new Task();
        task.setTaskCount(100_000);

        // создаём объект одноместного семафора
        Semaphore semaphore = new Semaphore();

        // поток, который формирует набор заданий для интегрирования
        Generator generator = new Generator(task, semaphore);
        // поток, который вычисляет значения интегралов функций
        Integrator integrator = new Integrator(task, semaphore);

        generator.setPriority(generatorPriority);
        integrator.setPriority(integratorPriority);
        System.out.printf("Запуск сложных потоков (Generator: %d, Integrator: %d)%n", generator.getPriority(), integrator.getPriority());

        // метод start() класса Thread запускает новый поток выполнения,
        // в котором Java автоматически вызывает метод run()
        generator.start();
        integrator.start();

        try {
            // Thread.sleep(50) приостанавливает выполнение основного потока на 50 миллисекунд
            Thread.sleep(50);
        } finally {
            // interrupt() метод класса Thread, который отправляет потоку запрос на прерывание
            // interrupt() не завершает поток принудительно
            generator.interrupt();
            integrator.interrupt();
        }

        // дожидаемся завершения обоих потоков перед следующим экспериментом
        // join() не завершает и не приостанавливает поток, у которого он вызван
        // join() приостанавливает текущий поток до завершения указанного
        generator.join();
        integrator.join();

        System.out.println("Запрошено прерывание потоков через 50мс");
        System.out.println();
    }
}
