package sudoku.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuadrantDimensionTest
{
    @Test
    void holdsWidthAndHeight()
    {
        QuadrantDimension dimension = new QuadrantDimension(3, 2);

        assertEquals(3, dimension.width());
        assertEquals(2, dimension.height());
    }

    @Test
    void sameSizeIsEqual()
    {
        assertEquals(new QuadrantDimension(3, 3), new QuadrantDimension(3, 3));
        assertEquals(new QuadrantDimension(3, 3).hashCode(), new QuadrantDimension(3, 3).hashCode());
    }

    @Test
    void widthAndHeightAreNotInterchangeable()
    {
        assertNotEquals(new QuadrantDimension(3, 2), new QuadrantDimension(2, 3));
    }

    @Test
    void refusesBoxesSmallerThanOneCell()
    {
        assertThrows(IllegalArgumentException.class, () -> new QuadrantDimension(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new QuadrantDimension(3, 0));
        assertThrows(IllegalArgumentException.class, () -> new QuadrantDimension(-1, 3));
    }

    @Test
    void boardSizeComesFromTheBox()
    {
        assertEquals(6, new Board(new QuadrantDimension(3, 2)).getDimension());
        assertEquals(new QuadrantDimension(3, 2), new Board(new QuadrantDimension(3, 2)).getQuadrantDimension());
    }
}
