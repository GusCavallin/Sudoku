package sudoku.model;

/**
 * The size of one box (quadrant) of a board: width × height cells.
 * A 9×9 board has 3×3 boxes; a 6×6 board can have 3×2 boxes.
 * The board is (width × height) cells on each side.
 *
 * @author Gustavo L. Cavallin
 * Date: Dec 9, 2026
 */
public record QuadrantDimension(int width, int height)
{
    public QuadrantDimension
    {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("A box must be at least 1×1 cells, not " + width + "×" + height + ".");
        }
    }
}
