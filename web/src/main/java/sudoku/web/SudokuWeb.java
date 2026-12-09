package sudoku.web;

import org.teavm.jso.JSExport;
import sudoku.model.QuadrantDimension;
import sudoku.generator.BoardGenerator;
import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.utils.Log;

/**
 * The game's generator and solver, exported to JavaScript by TeaVM.
 * Boards travel as comma-separated digits, row by row (0 = empty);
 * results come back as JSON strings.
 */
public class SudokuWeb
{
    public static void main(String[] args)
    {
        // Nothing to start: the page calls the exported functions.
    }

    /**
     * Generates a puzzle, exactly as the game's "Generate board..." does.
     *
     * @param difficulty EASY, MODERATE or DIFFICULT
     */
    @JSExport
    public static String generate(int seed, int quadrantWidth, int quadrantHeight, String difficulty)
    {
        long start = System.currentTimeMillis();
        try {
            BoardGenerator generator = new BoardGenerator(quadrantWidth, quadrantHeight, seed, Log.ignoreLog());
            Board board = generator.generateBoard(BoardComplexity.valueOf(difficulty));
            return "{\"name\":\"" + board.getName() + "\",\"cells\":[" + cells(board) + "],\"empty\":"
                    + board.countEmptyCells() + ",\"millis\":" + (System.currentTimeMillis() - start) + "}";
        } catch (SudokuException | RuntimeException e) {
            return error(e);
        }
    }

    /**
     * Solves a puzzle, exactly as the game's "Show solution" does.
     */
    @JSExport
    public static String solve(String cells, int quadrantWidth, int quadrantHeight)
    {
        long start = System.currentTimeMillis();
        try {
            Board board = new Board("web", new QuadrantDimension(quadrantWidth, quadrantHeight));
            String[] values = cells.split(",");
            int dimension = board.getDimension();
            for (int i = 0; i < values.length; i++) {
                board.setCell(i % dimension, i / dimension, Integer.parseInt(values[i].trim()));
            }
            Solver solver = new Solver(board);
            solver.solve();
            Board solution = solver.getBoard();
            return "{\"solved\":" + solution.isSolved() + ",\"complexity\":\"" + solver.getComplexity()
                    + "\",\"cells\":[" + cells(solution) + "],\"millis\":" + (System.currentTimeMillis() - start) + "}";
        } catch (SudokuException | RuntimeException e) {
            return error(e);
        }
    }

    /** Debug: the board after phase 1 (adding clues), before clues are removed. */
    @JSExport
    public static String addClues(int seed, int quadrantWidth, int quadrantHeight, String difficulty)
    {
        try {
            BoardGenerator generator = new BoardGenerator(quadrantWidth, quadrantHeight, seed, Log.ignoreLog());
            Board board = generator.generateBoardByRandomAddition(BoardComplexity.valueOf(difficulty));
            return "{\"cells\":[" + cells(board) + "],\"empty\":" + board.countEmptyCells() + "}";
        } catch (SudokuException | RuntimeException e) {
            return error(e);
        }
    }

    /** Debug: the first numbers java.util.Random gives for a seed. */
    @JSExport
    public static String randomInts(int seed, int count, int bound)
    {
        sudoku.utils.JavaRandom random = new sudoku.utils.JavaRandom(seed);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(i == 0 ? "" : ",").append(random.nextInt(bound));
        }
        return sb.toString();
    }

    /** Row by row: y outside, x inside, as the game draws the board. */
    private static String cells(AbstractBoard board)
    {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < board.getDimension(); y++) {
            for (int x = 0; x < board.getDimension(); x++) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(board.getCell(x, y));
            }
        }
        return sb.toString();
    }

    private static String error(Exception e)
    {
        String message = String.valueOf(e.getMessage()).replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
        return "{\"error\":\"" + e.getClass().getSimpleName() + "\",\"message\":\"" + message + "\"}";
    }
}
