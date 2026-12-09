package sudoku.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sudoku.TestBoards;
import sudoku.io.SudokuXmlFormat;
import sudoku.model.Board;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class StepByStepFilesTest
{
    @TempDir
    Path tempDir;

    @Test
    void savesOneBoardFilePerStep() throws SudokuException, IOException
    {
        File folder = tempDir.resolve("stepByStep").toFile();
        StepByStepFiles files = new StepByStepFiles(folder);
        Board puzzle = TestBoards.board("Sudoku_1.xml");

        Solver solver = new Solver(puzzle, files);
        solver.solve();

        String[] names = folder.list();
        assertNotNull(names, "the folder should be created");
        assertNull(files.getFirstError());
        assertEquals(files.getFilesWritten(), names.length);
        assertTrue(names.length > 0);
        for (String name : names) {
            assertTrue(name.matches("\\Q" + puzzle.getName() + "\\E \\(\\d+, \\d+, \\d+\\)\\.xml"), "file name: " + name);
        }

        // The step with the most rounds counted is the solution.
        String last = Arrays.stream(names).max((a, b) -> Integer.compare(rounds(a), rounds(b))).orElseThrow();
        assertEquals(solver.getBoard(), SudokuXmlFormat.readBoard(new File(folder, last)));
    }

    @Test
    void reportsAFolderThatCannotBeCreated() throws SudokuException, IOException
    {
        File blocker = tempDir.resolve("not-a-folder").toFile();
        Files.writeString(blocker.toPath(), "a file where the folder should go");
        StepByStepFiles files = new StepByStepFiles(blocker);

        new Solver(TestBoards.board("Sudoku_1.xml"), files).solve();

        assertNotNull(files.getFirstError());
        assertEquals(0, files.getFilesWritten());
    }

    /** "1 (3, 1, 0).xml" -> 4: all rounds counted. */
    private static int rounds(String fileName)
    {
        String counts = fileName.substring(fileName.lastIndexOf('(') + 1, fileName.lastIndexOf(')'));
        return Arrays.stream(counts.split(", ")).mapToInt(Integer::parseInt).sum();
    }
}
