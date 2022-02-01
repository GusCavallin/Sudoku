SET CODE="F:\==User Home==\IdeaProjects\- Games -"
SET JAVAHOME="C:\Program Files\Java\jdk1.8.0_144"

SET CLASSPATH=.;%CODE%\Sudoku\classes

call %JAVAHOME%\bin\java -Dswing.aatext=true -Dswing.plaf.metal.controlFont="Tahoma" -Dswing.plaf.metal.userFont=Tahoma -classpath %CLASSPATH% sudoku.ui.Sudoku
