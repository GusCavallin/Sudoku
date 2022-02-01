@echo off
REM SET CODE="F:\==User Home==\IdeaProjects\- Games -"
SET CODE="C:\Users\Gustavo\IdeaProjects\- Games -"
SET JAVA_HOME="C:\Program Files\Java\jdk1.8.0_231"
set OLD_PATH=%CD%
cd %CODE%\Sudoku\classes

REM call %JAVA_HOME%\bin\jar -help
call %JAVA_HOME%\bin\jar cvfm sudoku.jar %CODE%\Sudoku\resources\manifest.mf -C %CODE%\Sudoku\classes .
move sudoku.jar %CODE%\Sudoku\dist
%OLD_PATH:~0,2%
cd %OLD_PATH%
pause
