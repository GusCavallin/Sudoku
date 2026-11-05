package sudoku.model;

import sudoku.io.SudokuXmlFormat;
import sudoku.model.exceptions.InvalidValueOnCellException;

import java.awt.*;
import java.io.File;
import java.io.IOException;

import static sudoku.generator.SolverTest.INITIAL_BOARD_PATH;

public class BoardTest
{
    /**
     * Creates a sample board
     */
    private static Board sampleBoard() throws InvalidValueOnCellException
    {
        Board board = new Board("145", new Dimension(3, 3));

        // Quadrant [0][0]
        board.setCell(1, 0, 2);
        board.setCell(1, 2, 1);

        // Quadrant [1][0]
        board.setCell(4, 1, 8);
        board.setCell(4, 2, 7);
        board.setCell(5, 2, 4);

        // Quadrant [2][0]
        board.setCell(8, 0, 5);
        board.setCell(8, 1, 9);
        board.setCell(8, 2, 2);

        // Quadrant [0][1]
        board.setCell(0, 3, 2);
        board.setCell(0, 4, 8);
        board.setCell(2, 5, 5);

        // Quadrant [1][1]
        board.setCell(4, 4, 5);

        // Quadrant [2][1]
        board.setCell(7, 3, 9);
        board.setCell(8, 4, 7);
        board.setCell(7, 5, 4);

        // Quadrant [0][2]
        board.setCell(0, 6, 9);
        board.setCell(1, 6, 4);
        board.setCell(2, 6, 3);

        // Quadrant [1][2]
        board.setCell(3, 7, 7);
        board.setCell(5, 6, 1);

        // Quadrant [1][2]
        board.setCell(6, 7, 2);
        board.setCell(8, 7, 8);

        return board;
    }

    private static Board testBoard() throws InvalidValueOnCellException
    {
        Board board = new Board("test", new Dimension(3, 3));
        // Quadrant [0][0]
        board.setCell(2, 0, 5);
//        board.setCell(1, 2, 1);
        return board;
    }

    public static void main(String[] args)
    {
        try {
            Board board = sampleBoard();
            System.out.println(board);

            System.out.println("--------------------------------------------------");
            board = testBoard();
            System.out.println(board);
            SudokuXmlFormat.writeBoard(board, new File(INITIAL_BOARD_PATH, "test.xml"));
        } catch (InvalidValueOnCellException | IOException exc) {
            exc.printStackTrace();
        }
    }
}
