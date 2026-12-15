package functions;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class TabulatedFunctions {
    private static TabulatedFunctionFactory factory = new ArrayTabulatedFunction.ArrayTabulatedFunctionFactory();

    public static void setTabulatedFunctionFactory(TabulatedFunctionFactory factory) {
        TabulatedFunctions.factory = factory;
    }

    public static TabulatedFunction createTabulatedFunction(double leftX, double rightX, int pointsCount) {
        return factory.createTabulatedFunction(leftX, rightX, pointsCount);
    }

    public static TabulatedFunction createTabulatedFunction(double leftX, double rightX, double[] values) {
        return factory.createTabulatedFunction(leftX, rightX, values);
    }

    public static TabulatedFunction createTabulatedFunction(FunctionPoint[] points) {
        return factory.createTabulatedFunction(points);
    }

    public static TabulatedFunction createTabulatedFunction(Class<? extends TabulatedFunction> clazz, double leftX, double rightX, int pointsCount) {
        // Class — класс Java, объекты которого содержат информацию о других классах
        // ? — неизвестный заранее тип
        // extends TabulatedFunction — ограничение, позволяющее передавать только классы, совместимые с интерфейсом TabulatedFunction

        try {
            // getConstructor() ищет публичный конструктор в переданном классе по типам его параметров
            Constructor<? extends TabulatedFunction> constructor = clazz.getConstructor(double.class, double.class, int.class);
            // newInstance() вызывает найденный конструктор с конкретными значениями параметров и возвращает созданный объект
            return constructor.newInstance(leftX, rightX, pointsCount);

        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            // NoSuchMethodException — конструктор не найден
            // InstantiationException — невозможно создать экземпляр класса
            // IllegalAccessException — нет доступа к конструктору
            // InvocationTargetException — сам конструктор выбросил исключение
            throw new IllegalArgumentException(e);
        }
    }

    public static TabulatedFunction createTabulatedFunction(Class<? extends TabulatedFunction> clazz, double leftX, double rightX, double[] values) {
        // Class — класс Java, объекты которого содержат информацию о других классах
        // ? — неизвестный заранее тип
        // extends TabulatedFunction — ограничение, позволяющее передавать только классы, совместимые с интерфейсом TabulatedFunction

        try {
            // getConstructor() ищет публичный конструктор в переданном классе по типам его параметров
            Constructor<? extends TabulatedFunction> constructor = clazz.getConstructor(double.class, double.class, double[].class);
            // newInstance() вызывает найденный конструктор с конкретными значениями параметров и возвращает созданный объект
            return constructor.newInstance(leftX, rightX, values);

        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            // NoSuchMethodException — конструктор не найден
            // InstantiationException — невозможно создать экземпляр класса
            // IllegalAccessException — нет доступа к конструктору
            // InvocationTargetException — сам конструктор выбросил исключение
            throw new IllegalArgumentException(e);
        }
    }

    public static TabulatedFunction createTabulatedFunction(Class<? extends TabulatedFunction> clazz, FunctionPoint[] points) {
        // Class — класс Java, объекты которого содержат информацию о других классах
        // ? — неизвестный заранее тип
        // extends TabulatedFunction — ограничение, позволяющее передавать только классы, совместимые с интерфейсом TabulatedFunction

        try {
            // getConstructor() ищет публичный конструктор в переданном классе по типам его параметров
            Constructor<? extends TabulatedFunction> constructor = clazz.getConstructor(FunctionPoint[].class);
            // newInstance() вызывает найденный конструктор с конкретными значениями параметров и возвращает созданный объект
            // если просто передать points, Java воспримет элементы массива как отдельные аргументы конструктора
            // приведение к Object позволяет передать весь массив как один аргумент
            return constructor.newInstance((Object) points);

        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            // NoSuchMethodException — конструктор не найден
            // InstantiationException — невозможно создать экземпляр класса
            // IllegalAccessException — нет доступа к конструктору
            // InvocationTargetException — сам конструктор выбросил исключение
            throw new IllegalArgumentException(e);
        }
    }

    private TabulatedFunctions() {
        // Приватный конструктор доступен только внутри самого класса,
        // поэтому снаружи объект создать нельзя.
        // Если конструктор не объявить вообще, Java добавит публичный конструктор по умолчанию,
        // и new TabulatedFunctions() будет работать.
    }

    public static TabulatedFunction tabulate(Function function, double leftX, double rightX, int pointsCount) throws IllegalArgumentException {
        if (leftX < function.getLeftDomainBorder() || rightX > function.getRightDomainBorder()) {
            throw new IllegalArgumentException("Границы табулирования выходят за область определения функции.");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница табулирования больше или равна правой.");
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        double step = (rightX - leftX) / (pointsCount - 1);
        double[] values = new double[pointsCount];

        for (int i = 0; i < pointsCount - 1; i++) {
            values[i] = function.getFunctionValue(leftX + i * step);
        }
        values[pointsCount - 1] = function.getFunctionValue(rightX);

        return createTabulatedFunction(leftX, rightX, values);
    }

    public static TabulatedFunction tabulate(Class<? extends TabulatedFunction> clazz, Function function, double leftX, double rightX, int pointsCount) {
        // Class — класс Java, объекты которого содержат информацию о других классах
        // ? — неизвестный заранее тип
        // extends TabulatedFunction — ограничение, позволяющее передавать только классы, совместимые с интерфейсом TabulatedFunction

        if (leftX < function.getLeftDomainBorder() || rightX > function.getRightDomainBorder()) {
            throw new IllegalArgumentException("Границы табулирования выходят за область определения функции.");
        }
        if (leftX >= rightX) {
            throw new IllegalArgumentException("Левая граница табулирования больше или равна правой.");
        }
        if (pointsCount < 2) {
            throw new IllegalArgumentException("Предлагаемое количество точек меньше двух.");
        }

        double step = (rightX - leftX) / (pointsCount - 1);
        double[] values = new double[pointsCount];

        for (int i = 0; i < pointsCount - 1; i++) {
            values[i] = function.getFunctionValue(leftX + i * step);
        }

        values[pointsCount - 1] = function.getFunctionValue(rightX);

        return createTabulatedFunction(clazz, leftX, rightX, values);
    }

    // вывод табулированной функции в байтовый поток
    // OutputStream абстрактный базовый класс из java.io для всех потоков, которые записывают байты
    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) throws IOException {
        // IOException проверяемое исключение, возникает, когда операция ввода-вывода не может
        // выполниться по внешней причине (проблемы с файлом, диском, доступом и т.д.)

        // DataOutputStream обертка над OutputStream, которая записывает
        // примитивные типы Java (int, double, boolean и т.д.) в двоичном виде
        DataOutputStream dataOut = new DataOutputStream(out);

        int count = function.getPointsCount();
        // writeInt() записывает int в поток как 4 байта
        dataOut.writeInt(count);
        // записываем координаты точек в поток
        for (int i = 0; i < count; i++) {
            dataOut.writeDouble(function.getPointX(i));
            dataOut.writeDouble(function.getPointY(i));
        }

        // flush() проходит по всей цепочке оберток и опустошает каждый встретившийся буфер:
        // если поток держит записанные байты во внутреннем буфере, он обязан немедленно передать их дальше
        dataOut.flush();
        // close() не вызываем, потому что закрытие обертки закрыло бы
        // исходный поток, который принадлежит вызывающему коду
    }

    // ввод табулированной функции из байтового потока
    // InputStream абстрактный базовый класс из java.io для всех потоков, которые читают байты
    public static TabulatedFunction inputTabulatedFunction(InputStream in) throws IOException {
        // IOException проверяемое исключение, возникает, когда операция ввода-вывода не может
        // выполниться по внешней причине (проблемы с файлом, диском, доступом и т.д.)

        // DataInputStream обертка над InputStream, которая читает примитивные типы Java из двоичных данных
        DataInputStream dataIn = new DataInputStream(in);

        // readInt() читает из потока следующие 4 байта (размер int) и собирает из них int
        // readDouble() читает из потока следующие 8 байт (размер double) и собирает из них double
        int count = dataIn.readInt();
        FunctionPoint[] points = new FunctionPoint[count];

        for (int i = 0; i < count; i++) {
            double x = dataIn.readDouble();
            double y = dataIn.readDouble();
            points[i] = new FunctionPoint(x, y);
        }

        return createTabulatedFunction(points);
    }

    public static TabulatedFunction inputTabulatedFunction(Class<? extends TabulatedFunction> clazz, InputStream in) throws IOException {
        // Class — класс Java, объекты которого содержат информацию о других классах
        // ? — неизвестный заранее тип
        // extends TabulatedFunction — ограничение, позволяющее передавать только классы, совместимые с интерфейсом TabulatedFunction

        DataInputStream dataIn = new DataInputStream(in);

        int count = dataIn.readInt();
        FunctionPoint[] points = new FunctionPoint[count];

        for (int i = 0; i < count; i++) {
            double x = dataIn.readDouble();
            double y = dataIn.readDouble();
            points[i] = new FunctionPoint(x, y);
        }

        return createTabulatedFunction(clazz, points);
    }

    // запись табулированной функции в символьный поток
    // Writer абстрактный базовый класс из java.io для всех потоков, которые записывают символы
    public static void writeTabulatedFunction(TabulatedFunction function, Writer out) throws IOException {
        // IOException проверяемое исключение, возникает, когда операция ввода-вывода не может
        // выполниться по внешней причине (проблемы с файлом, диском, доступом и т.д.)

        // PrintWriter обертка над Writer, которая умеет печатать любые значения как текст
        PrintWriter writer = new PrintWriter(out);

        int count = function.getPointsCount();
        // print() записывает в поток текстом (символами)
        writer.print(count);
        for (int i = 0; i < count; i++) {
            writer.print(" ");
            writer.print(function.getPointX(i));
            writer.print(" ");
            writer.print(function.getPointY(i));
        }
        // flush() проходит по всей цепочке оберток и опустошает каждый встретившийся буфер:
        // если поток держит записанные байты во внутреннем буфере, он обязан немедленно передать их дальше
        writer.flush();

        // PrintWriter не выбрасывает IOException, а запоминает ошибку внутри
        // проверяем её и пробрасываем наружу, чтобы ошибка не потерялась
        if (writer.checkError()) {
            throw new IOException("Ошибка записи табулированной функции в символьный поток.");
        }
    }

    // чтение табулированной функции из символьного потока
    // Reader абстрактный базовый класс из java.io для всех потоков, которые читают символы
    public static TabulatedFunction readTabulatedFunction(Reader in) throws IOException {
        // IOException проверяемое исключение, возникает, когда операция ввода-вывода не может
        // выполниться по внешней причине (проблемы с файлом, диском, доступом и т.д.)

        // StreamTokenizer класс из java.io, который разбивает символьный поток на токены: слова, числа, отдельные символы
        StreamTokenizer tokenizer = new StreamTokenizer(in);
        // встроенный разбор чисел StreamTokenizer не понимает записи
        // вида 1.0E7 и -Infinity, поэтому настраиваем самостоятельно
        // resetSyntax() сбрасывает все правила разбора: каждый символ становится отдельным токеном
        tokenizer.resetSyntax();
        // wordChars(low, hi) объявляет символы с кодами от low до hi словесными,
        // идущие подряд словесные символы склеиваются в одно слово, т.е. в один токен
        // диапазон от 33 до 255: все символы, кроме пробельных
        tokenizer.wordChars(33, 255);
        // whitespaceChars(low, hi) объявляет символы с кодами от low до hi пробельными, то есть разделителями
        // диапазон от 0 до 32: 32 управляющих (коды 0–31) и пробел (32)
        tokenizer.whitespaceChars(0, 32);

        // nextToken() читает из потока следующий токен и сохраняет его в поле tokenizer.sval
        tokenizer.nextToken();
        // Integer.parseInt(s) превращает строку в int
        // Double.parseDouble(s) превращает строку в double
        int count = Integer.parseInt(tokenizer.sval);
        FunctionPoint[] points = new FunctionPoint[count];
        for (int i = 0; i < count; i++) {
            tokenizer.nextToken();
            double x = Double.parseDouble(tokenizer.sval);
            tokenizer.nextToken();
            double y = Double.parseDouble(tokenizer.sval);
            points[i] = new FunctionPoint(x, y);
        }

        return createTabulatedFunction(points);
    }

    public static TabulatedFunction readTabulatedFunction(Class<? extends TabulatedFunction> clazz, Reader in) throws IOException {
        // Class — класс Java, объекты которого содержат информацию о других классах
        // ? — неизвестный заранее тип
        // extends TabulatedFunction — ограничение, позволяющее передавать только классы, совместимые с интерфейсом TabulatedFunction

        StreamTokenizer tokenizer = new StreamTokenizer(in);

        tokenizer.resetSyntax();
        tokenizer.wordChars(33, 255);
        tokenizer.whitespaceChars(0, 32);

        tokenizer.nextToken();

        int count = Integer.parseInt(tokenizer.sval);
        FunctionPoint[] points = new FunctionPoint[count];

        for (int i = 0; i < count; i++) {
            tokenizer.nextToken();
            double x = Double.parseDouble(tokenizer.sval);

            tokenizer.nextToken();
            double y = Double.parseDouble(tokenizer.sval);

            points[i] = new FunctionPoint(x, y);
        }

        return createTabulatedFunction(clazz, points);
    }
}
