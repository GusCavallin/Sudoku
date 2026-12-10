package sudoku.utils;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 28, 2007
 * Time: 10:28:28 AM
 */
public class ExceptionPrinter
{
    public static String getStackTrace(Throwable t)
    {
        StringBuilder stack = new StringBuilder();
        stack.append(t.getClass().getName());
        stack.append(": ");
        stack.append(t.getMessage());
        for (int i = 0; i < t.getStackTrace().length; i++) {
            stack.append("\n\tat ");
            stack.append(t.getStackTrace()[i]);
        }
        if (t.getCause() != null) {
            stack.append("\nCaused by: ");
            stack.append(getStackTrace(t.getCause()));
        }
        return stack.toString();
    }

    public static String printStackTrace(StackTraceElement[] stackTrace)
    {
        StringBuilder stack = new StringBuilder();
        for (StackTraceElement aStackTrace : stackTrace) {
            stack.append("\n\tat ");
            stack.append(aStackTrace);
        }
        return stack.toString();
    }

    public static void main(String[] args)
    {
        // UNIT TEST
        Exception a = new Exception("A is the main one");
        a.initCause(new Exception("B is the cause"));

        System.out.println("Result: " + getStackTrace(a));
    }
}
