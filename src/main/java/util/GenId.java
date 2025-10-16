package util;


public class GenId {
    private static int counterTask = 0;

    public static int setTaskId(){
        return ++counterTask;
    }

}