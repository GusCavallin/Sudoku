package sudoku.model;

import org.junit.jupiter.api.Test;
import sudoku.TestBoards;
import sudoku.model.exceptions.InvalidValueOnCellException;
import sudoku.utils.Point;
import sudoku.model.QuadrantDimension;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest
{
    /**
     * The sample board from the original test program: puzzle "145".
     */
    private static Board sampleBoard() throws InvalidValueOnCellException
    {
        Board board = new Board("145", new QuadrantDimension(3, 3));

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

        // Quadrant [2][2]
        board.setCell(6, 7, 2);
        board.setCell(8, 7, 8);

        return board;
    }

    @Test
    void newBoardIsEmpty()
    {
        Board board = new Board("empty", new QuadrantDimension(3, 3));

        assertEquals(9, board.getDimension());
        assertTrue(board.isEmpty());
        assertFalse(board.isSolved());
        assertEquals(81, board.countEmptyCells());
    }

    @Test
    void boardSizeComesFromQuadrantSize()
    {
        assertEquals(6, new Board(new QuadrantDimension(3, 2)).getDimension());
        assertEquals(16, new Board(new QuadrantDimension(4, 4)).getDimension());
    }

    @Test
    void setCellStoresValue() throws InvalidValueOnCellException
    {
        Board board = new Board(new QuadrantDimension(3, 3));
        board.setCell(2, 0, 5);

        assertEquals(5, board.getCell(2, 0));
        assertTrue(board.isCellFilled(2, 0));
        assertEquals(80, board.countEmptyCells());
    }

    @Test
    void setCellRejectsValuesOutsideTheBoard()
    {
        Board board = new Board(new QuadrantDimension(3, 3));

        assertThrows(InvalidValueOnCellException.class, () -> board.setCell(0, 0, 10));
        assertThrows(InvalidValueOnCellException.class, () -> board.setCell(0, 0, -1));
    }

    @Test
    void setCellEmptyClearsCell() throws InvalidValueOnCellException
    {
        Board board = new Board(new QuadrantDimension(3, 3));
        board.setCell(4, 4, 7);
        board.setCellEmpty(4, 4);

        assertTrue(board.isEmpty());
    }

    @Test
    void sampleBoardMatchesSavedPuzzle145() throws InvalidValueOnCellException
    {
        Board board = sampleBoard();

        assertEquals(TestBoards.board("145.xml"), board);
        assertEquals(59, board.countEmptyCells());
        assertEquals(22, board.getFilledCells().size());
        assertTrue(board.getFilledCells().contains(new Point(1, 0)));
    }

    @Test
    void solvedBoardIsComplete()
    {
        Board board = TestBoards.board("Automorphic_Solved.xml");

        assertTrue(board.isSolved());
        assertEquals(0, board.countEmptyCells());
    }

    @Test
    void copyIsEqualWithSameHashCode() throws InvalidValueOnCellException
    {
        Board board = sampleBoard();
        Board copy = new Board(board);

        assertEquals(board, copy);
        assertEquals(board.hashCode(), copy.hashCode());
        assertEquals(board.getName(), copy.getName());
    }

    @Test
    void hashCodeDependsOnContentNotOnOrderOfMoves() throws InvalidValueOnCellException
    {
        Board a = new Board(new QuadrantDimension(3, 3));
        a.setCell(0, 0, 1);
        a.setCell(8, 8, 9);

        Board b = new Board(new QuadrantDimension(3, 3));
        b.setCell(8, 8, 4);
        b.setCell(8, 8, 9);
        b.setCell(0, 0, 1);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void boardsWithDifferentCellsAreNotEqual() throws InvalidValueOnCellException
    {
        Board board = sampleBoard();
        Board other = new Board(board);
        other.setCell(0, 0, 3);

        assertNotEquals(board, other);
    }
}
