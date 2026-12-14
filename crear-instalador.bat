@echo off

set JPACKAGE=jpackage
if defined JAVA_HOME set JPACKAGE="%JAVA_HOME%\bin\jpackage"

copy /Y target\tiendadiscos-1.0.jar target\libs\ >nul
xcopy /E /I /Y media target\libs\media >nul

%JPACKAGE% --type exe ^
  --name TiendaDiscos ^
  --app-version 1.0 ^
  --vendor "Duoc UC" ^
  --input target\libs ^
  --main-jar tiendadiscos-1.0.jar ^
  --main-class cl.duoc.tiendadiscos.Launcher ^
  --icon icono.ico ^
  --dest instalador ^
  --win-per-user-install ^
  --win-shortcut ^
  --win-menu

pause
