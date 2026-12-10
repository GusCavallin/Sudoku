package sudoku.utils;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 21, 2006
 * Time: 11:08:21 PM
 */
public class Log
    implements Serializable
{
    private static final SimpleDateFormat sdFormat = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss.SSS");
    private static final SimpleDateFormat compactFormat = new SimpleDateFormat("yyyyMMdd-HHmmss");
    private Writer bw;
    private boolean debugEnabled = false;

    private Log()
    {
        this(GENERATE);
    }

    private Log(int type)
    {
        this(type, null);
    }

    private Log(int type, String postfix)
    {
        if (type == GENERATE) {
            try {
                File dir = new File(System.getProperty("user.dir") + "/log");
                if (!dir.exists()) {
                    dir.mkdir();
                }
                String prefix = "SudokuGame_" + compactFormat.format(new Date()) + ((postfix != null)? "_" + postfix:"");
                File file = new File(dir, prefix + SUFFIX);
                if (file.exists()) {
                    file = File.createTempFile(prefix + "_", SUFFIX, dir);
                }
                bw = new BufferedWriter(new FileWriter(file)); // TODO
                // bw.write(ExceptionPrinter.printStackTrace(Thread.currentThread().getStackTrace())); // TODO; Never printed
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (type == STDOUT) {
            bw = new OutputStreamWriter(System.out);
        } else {
            bw = null;
        }
    }

    public void println(String msg, Throwable exc)
    {
//        String str = "\nException: " + exc;
//        if (msg != null) {
//            str = msg + str;
//        }
//        for (StackTraceElement trace : exc.getStackTrace()) {
//            str += "\n\tat " + trace;
//        }
        String str = "";
        if (msg != null) {
            str = msg + "\n";
        }
        str += ExceptionPrinter.getStackTrace(exc);

        println(str);
    }

    public void println(Throwable exc)
    {
        println(null, exc);
    }

    public void debug(Object msg)
    {
        if (debugEnabled) {
            println("<Debug>" + msg);
        }
    }

    public void println(Object msg)
    {
        if (bw != null) {
            try {
                bw.write(sdFormat.format(new Date()) + "|" + msg);
                bw.write('\n');
            } catch (IOException e) {
                e.printStackTrace();  // ToDo
            }
        }
    }

    public void close()
    {
        if (bw != null) {
            try {
                // bw.flush(); // Not necessary
                bw.close();
            } catch (IOException e) {
                e.printStackTrace();  // ToDo
            }
        }
    }

    public void flush()
    {
        if (bw != null) {
            try {
                bw.flush();
            } catch (IOException e) {
                e.printStackTrace();  // ToDo
            }
        }
    }

    public static Log ignoreLog()
    {
        if (ignoreLog == null) {
            ignoreLog = new Log(IGNORE);
        }
        return ignoreLog;
    }

    public static Log generateLog()
    {
        if (generateLog == null) {
            generateLog = new Log();
        }
        return generateLog;
    }

    public static Log stdoutLog()
    {
        if (stdoutLog == null) {
            stdoutLog = new Log(STDOUT);
        }
        return stdoutLog;
    }

    public static void closeAll()
    {
        if (generateLog != null) {
            generateLog.close();
            generateLog = null;
        }
        if (stdoutLog != null) {
            stdoutLog.flush();   // I guess I should not close it.
        }
        // Ignore other cases.
    }

    public void enableDebug(boolean enabled)
    {
        debugEnabled = enabled;
    }

    private static final int IGNORE = 0;
    private static final int GENERATE = 1;
    private static final int STDOUT = 2;

    private static final String SUFFIX = ".log";

    private static Log ignoreLog = null;
    private static Log generateLog = null;
    private static Log stdoutLog = null;
}
