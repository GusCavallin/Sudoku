package sudoku.model.breadthfirst;

public enum InsertResult
{
    SUCCESSFUL ("Successful"),
    DUPLICATED_NODE ("Duplicated Node"),
    DIFFERENT_SOLUTION ("Different Solution");

    private final String displayName;

    InsertResult(String displayName)
    {
        this.displayName = displayName;
    }

    public String toString()
    {
        return displayName;
    }
}
