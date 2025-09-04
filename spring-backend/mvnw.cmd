@echo off
echo Starting Maven...
echo.

REM Set Java 21 explicitly
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=C:\Program Files\Java\jdk-21\bin;%PATH%"

REM Check if Java 21 is available
"%JAVA_HOME%\bin\java" -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java 21 is not installed at %JAVA_HOME%
    echo Please install Java 21 and try again
    pause
    exit /b 1
)

REM Check if Maven is installed
mvn -version >nul 2>&1
if not errorlevel 1 (
    echo Using installed Maven...
    mvn %*
    goto :end
)

REM If Maven not found, download Maven directly
echo Maven not found, downloading Maven...
if not exist "maven" (
    mkdir "maven" 2>nul
    echo Downloading Maven 3.9.6...
    powershell -Command "& { $webclient = new-object System.Net.WebClient; [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $webclient.DownloadFile('https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip', 'maven\apache-maven-3.9.6-bin.zip') }"
    
    if exist "maven\apache-maven-3.9.6-bin.zip" (
        echo Extracting Maven...
        powershell -Command "& { Add-Type -AssemblyName System.IO.Compression.FileSystem; [System.IO.Compression.ZipFile]::ExtractToDirectory('maven\apache-maven-3.9.6-bin.zip', 'maven') }"
        echo Maven downloaded successfully!
    ) else (
        echo ERROR: Failed to download Maven
        goto :install_manual
    )
)

REM Use downloaded Maven with Java 21
if exist "maven\apache-maven-3.9.6\bin\mvn.cmd" (
    echo Using downloaded Maven with Java 21...
    set "MAVEN_OPTS=-Dmaven.compiler.source=21 -Dmaven.compiler.target=21 -Dmaven.compiler.release=21"
    call "maven\apache-maven-3.9.6\bin\mvn.cmd" %*
    goto :end
)

:install_manual
echo.
echo ERROR: Maven installation failed
echo.
echo Please install Maven manually:
echo 1. Download from: https://maven.apache.org/download.cgi
echo 2. Extract to: C:\Program Files\Apache\maven
echo 3. Add C:\Program Files\Apache\maven\bin to PATH
echo 4. Restart terminal and run: mvn spring-boot:run
echo.
echo Or use IntelliJ IDEA to open the project and run from there.
echo.
pause
exit /b 1

:end
echo.
echo Maven execution completed.
pause 