@echo off
echo Building with Android Studio's embedded JDK...
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
set PATH=%JAVA_HOME%\bin;%PATH%
gradlew.bat assembleDebug
