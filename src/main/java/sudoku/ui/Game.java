package sudoku.ui;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import sudoku.model.AbstractBoard;

import java.io.*;

/**
 * Created by Gustavo on 11/21/2014.
 */
public class Game
    implements Serializable
{
    protected AbstractBoard initialBoard; // TODO: There is no concept of INITIAL BOARD yet. A Board just opened will be considered as an INITIAL BOARD. This is a Workaround [see IB]
    protected AbstractBoard currentBoard; // The current board is the "game in progress"
    protected int[][][] auxiliaryCells;

    public Game()
    {
    }

    public Game(AbstractBoard initialBoard)
    {
        this.initialBoard = initialBoard;
        this.currentBoard = initialBoard;
        initAuxiliaryCells(initialBoard.getDimension(), BoardView.NUMBER_OF_AUXILIARY_CELLS);
    }

    public void initAuxiliaryCells(int boardDimension, int numberOfAuxiliaryCells)
    {
        if (auxiliaryCells == null || boardDimension != auxiliaryCells.length || numberOfAuxiliaryCells != auxiliaryCells[0][0].length) {
            auxiliaryCells = new int[boardDimension][boardDimension][numberOfAuxiliaryCells];
        }
    }
//    public void setInitialBoard(AbstractBoard initialBoard)
//    {
//        this.initialBoard = initialBoard;
//    }
//
//    public AbstractBoard getInitialBoard()
//    {
//        return initialBoard;
//    }

    public void store(File file)
            throws IOException
    {
        XStream xStream = new XStream(new DomDriver());

        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        xStream.toXML(this, bw);
        bw.close();
    }

    public static Game load(File file)
            throws IOException
    {
        XStream xStream = new XStream(new DomDriver());

        BufferedReader br = new BufferedReader(new FileReader(file));
        Game game = (Game)xStream.fromXML(br);
        br.close();

        return game;
    }

    public static String getSuggestedFilename(String boardName)
    {
        return (boardName != null? boardName:"Game") + "." + GAME_FILE_EXTENSION;
    }

    public static final String GAME_FILE_EXTENSION = "gxml";
}
