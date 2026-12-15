package threads;

import functions.Function;

// объект, хранящий описание одного задания
public class Task {
    private Function f;
    private double leftBorder;
    private double rightBorder;
    private double step;
    private int taskCount;

    public Function getFunction() {
        return f;
    }

    public void setFunction(Function f) {
        this.f = f;
    }

    public double getLeftBorder() {
        return leftBorder;
    }

    public void setLeftBorder(double leftBorder) {
        this.leftBorder = leftBorder;
    }

    public double getRightBorder() {
        return rightBorder;
    }

    public void setRightBorder(double rightBorder) {
        this.rightBorder = rightBorder;
    }

    public double getStep() {
        return step;
    }

    public void setStep(double step) {
        this.step = step;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(int taskCount) {
        this.taskCount = taskCount;
    }
}