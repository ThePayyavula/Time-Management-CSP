@echo off
if not exist out mkdir out
javac -d out ^
  src\Main.java ^
  src\model\Event.java ^
  src\model\Task.java ^
  src\model\ScheduledSession.java ^
  src\csp\Scheduler.java ^
  src\gui\DataStore.java ^
  src\gui\AddEventDialog.java ^
  src\gui\AddTaskDialog.java ^
  src\gui\TaskListPanel.java ^
  src\gui\WeeklyCalendarPanel.java ^
  src\gui\MainWindow.java

if %errorlevel% == 0 (
    echo.
    echo Compilation successful! Run 'run.bat' to start the app.
) else (
    echo.
    echo Compilation failed. Check errors above.
)
pause
