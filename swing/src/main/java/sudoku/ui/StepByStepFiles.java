package sudoku.ui;

import sudoku.io.SudokuXmlFormat;
import sudoku.model.Board;
import sudoku.model.NumberOfSteps;
import sudoku.solver.SolutionStepListener;

import java.io.File;
import java.io.IOException;

/**
 * Saves each step of a solution as a board file: "&lt;board name&gt; (&lt;steps&gt;).xml" in the given folder.
 * Used by "Save step-by-step solution".
 *
 * @author Gustavo L. Cavallin
 * Date: Dec 9, 2026
 */
public class StepByStepFiles
        implements SolutionStepListener
{
    private final File directory;
    private int filesWritten = 0;
    private IOException firstError = null;

    public StepByStepFiles(File directory)
    {
        this.directory = directory;
    }

    @Override
    public void onStep(Board board, NumberOfSteps steps)
    {
        if (firstError != null) {
            return;  // Stop after the first failure; it is reported once the solver is done.
        }
        try {
            if (!directory.isDirectory() && !directory.mkdirs()) {
                throw new IOException("Cannot create the folder " + directory.getAbsolutePath());
            }
            SudokuXmlFormat.writeBoard(board, new File(directory, board.getName() + " (" + steps + ").xml"));
            filesWritten++;
        } catch (IOException e) {
            firstError = e;
        }
    }

    public int getFilesWritten()
    {
        return filesWritten;
    }

    /**
     * The first file that could not be written, or null if all were.
     */
    public IOException getFirstError()
    {
        return firstError;
    }
}
