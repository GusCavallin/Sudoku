package sudoku.ui;

import sudoku.model.BoardComplexity;
import sudoku.model.QuadrantDimension;
import sudoku.utils.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/**
 * Created by Gustavo on 1/19/2016.
 */
public class SudokuProperties
{
    private Properties properties;
    private final Log log;

    public SudokuProperties(File propertiesFile, Log log)
    {
        this.log = log;
        readProperties(propertiesFile);
    }

    private void readProperties(File propertiesFile)
    {
        properties = new Properties();
        try (BufferedReader br = new BufferedReader(new FileReader(propertiesFile))) {
            properties.load(br);
        } catch (IOException exc) {
            log.println("Error loading preferences file '" + propertiesFile + "'. Defaults will be used.", exc);
            // Setting defaults
            properties.setProperty(QUADRANT_DIMENSION_WIDTH_PROPERTY, "3");
            properties.setProperty(QUADRANT_DIMENSION_HEIGHT_PROPERTY, "3");
            properties.setProperty(GENERATOR_DIFFICULTY_LEVEL_PROPERTY, BoardComplexity.MODERATE.name());
        }
    }

    boolean getGenerateOnStartUp()
    {
        return getBooleanProperty(GENERATE_ON_START_UP, true);
    }

    boolean getRetryOnGenerationError()
    {
        return getBooleanProperty(RETRY_ON_GENERATION_ERROR, true);
    }

    BoardComplexity getGeneratorDifficultyLevel()
    {
        return BoardComplexity.valueOf(getStringProperty(SudokuProperties.GENERATOR_DIFFICULTY_LEVEL_PROPERTY, BoardComplexity.MODERATE.toString()));
    }

    File getDefaultGamePath()
    {
        return new File(getStringProperty(DEFAULT_GAME_PATH, System.getProperty("user.dir")));
    }

    int getFontSize()
    {
        return getIntegerProperty(FONT_SIZE, DEFAULT_FONT_SIZE);
    }

    QuadrantDimension getQuadrantDimensions()
    {
        return new QuadrantDimension(
                getIntegerProperty(QUADRANT_DIMENSION_WIDTH_PROPERTY, DEFAULT_QUADRANT_DIMENSION_WIDTH),
                getIntegerProperty(QUADRANT_DIMENSION_HEIGHT_PROPERTY, DEFAULT_QUADRANT_DIMENSION_HEIGHT)
        );
    }

    boolean getConfirmGenerateRandom()
    {
        return getBooleanProperty(CONFIRM_GENERATE_RANDOM, true);
    }

    boolean getConfirmOverwrite()
    {
        return getBooleanProperty(CONFIRM_OVERWRITE, true);
    }

    boolean getConfirmRestartGame()
    {
        return getBooleanProperty(CONFIRM_RESTART_GAME, false);
    }

    boolean getConfirmClearInitialBoard()
    {
        return getBooleanProperty(CONFIRM_CLEAR_INITIAL_BOARD, true);
    }

    boolean getConfirmShowSolution()
    {
        return getBooleanProperty(CONFIRM_SHOW_SOLUTION, false);
    }

    boolean getConfirmQuitGame()
    {
        return getBooleanProperty(CONFIRM_QUIT, true);
    }

    /* -- Private methods -- */
    private boolean getBooleanProperty(String propertyName, boolean defaultValue)
    {
        return Boolean.parseBoolean(properties.getProperty(propertyName, Boolean.toString(defaultValue)));
    }

    private int getIntegerProperty(String propertyName, String defaultValue)
    {
        return Integer.parseInt(properties.getProperty(propertyName, defaultValue));
    }

    private String getStringProperty(String propertyName, String defaultValue)
    {
        return properties.getProperty(propertyName, defaultValue);
    }

    private static final String FONT_SIZE = "sudoku.font_size";
    private static final String DEFAULT_GAME_PATH = "sudoku.default_game_path";
    private static final String GENERATE_ON_START_UP = "sudoku.generate_on_start_up";
    private static final String RETRY_ON_GENERATION_ERROR = "sudoku.retry_on_generation_error";
    private static final String QUADRANT_DIMENSION_WIDTH_PROPERTY = "sudoku.quadrant_dimension.width";
    private static final String QUADRANT_DIMENSION_HEIGHT_PROPERTY = "sudoku.quadrant_dimension.height";
    private static final String GENERATOR_DIFFICULTY_LEVEL_PROPERTY = "sudoku.generator_difficulty_level";
    private static final String CONFIRM_GENERATE_RANDOM = "sudoku.confirm_generate_random";
    private static final String CONFIRM_OVERWRITE = "sudoku.confirm_overwrite";
    private static final String CONFIRM_RESTART_GAME = "sudoku.confirm_restart_game";
    private static final String CONFIRM_CLEAR_INITIAL_BOARD = "sudoku.confirm_clear_initial_board";
    private static final String CONFIRM_SHOW_SOLUTION = "sudoku.confirm_show_solution";
    private static final String CONFIRM_QUIT = "sudoku.confirm_quit";

    private static final String DEFAULT_FONT_SIZE = "24";  // 42 for 4K display. 30 for 2048x1152 display.
    private static final String DEFAULT_QUADRANT_DIMENSION_WIDTH = "3";
    private static final String DEFAULT_QUADRANT_DIMENSION_HEIGHT = "3";
}
