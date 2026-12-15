@echo off
chcp 936 >nul
setlocal EnableExtensions
title 社团物资驿站

set "ROOT=%~dp0"
if "%ROOT:~-1%"=="\" set "ROOT=%ROOT:~0,-1%"
set "JAR=%ROOT%\backend\target\campus-club-lending.jar"
set "DB_PASS=123456"
set "DB_NAME=campus_club_lending"
set "MY_PORT=3306"

rem ---------------------------------------------------------------------
rem  1. 定位工具链：JDK / Maven / MySQL
rem ---------------------------------------------------------------------
set "TC="
if defined TOOLCHAIN if exist "%TOOLCHAIN%\mysql\bin\mysqld.exe" set "TC=%TOOLCHAIN%"
if not defined TC if exist "%ROOT%\.toolchain\mysql\bin\mysqld.exe" set "TC=%ROOT%\.toolchain"
if not defined TC if exist "%ROOT%\..\.toolchain\mysql\bin\mysqld.exe" set "TC=%ROOT%\..\.toolchain"
if not defined TC if exist "D:\2\.toolchain\mysql\bin\mysqld.exe" set "TC=D:\2\.toolchain"
if defined TC call :STRIP_TC

set "JAVA="
if defined TC if exist "%TC%\jdk-21\bin\java.exe" set "JAVA=%TC%\jdk-21\bin\java.exe"
if not defined JAVA if exist "%ROOT%\.toolchain\jdk-21\bin\java.exe" set "JAVA=%ROOT%\.toolchain\jdk-21\bin\java.exe"
if not defined JAVA if exist "%ROOT%\..\.toolchain\jdk-21\bin\java.exe" set "JAVA=%ROOT%\..\.toolchain\jdk-21\bin\java.exe"
if not defined JAVA if exist "D:\2\tools\jdk21\jdk-21.0.13.1+2\bin\java.exe" set "JAVA=D:\2\tools\jdk21\jdk-21.0.13.1+2\bin\java.exe"
if not defined JAVA for /d %%D in ("D:\2\tools\jdk21\jdk-*") do if exist "%%D\bin\java.exe" set "JAVA=%%D\bin\java.exe"
if not defined JAVA if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
if not defined JAVA for /f "delims=" %%J in ('where java.exe 2^>nul') do if not defined JAVA set "JAVA=%%J"

set "MVN="
if defined TC if exist "%TC%\apache-maven-3.9.9\bin\mvn.cmd" set "MVN=%TC%\apache-maven-3.9.9\bin\mvn.cmd"
if not defined MVN for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do if not defined MVN set "MVN=%%M"

set "MYSQLCLI="
if defined TC if exist "%TC%\mysql\bin\mysql.exe" set "MYSQLCLI=%TC%\mysql\bin\mysql.exe"

if not defined JAVA (
    echo [错误] 找不到 JDK 21，请安装 JDK 21 或设置 JAVA_HOME。
    goto :HOLD
)

where node.exe >nul 2>&1
if errorlevel 1 if exist "D:\environment\node\node.exe" set "PATH=D:\environment\node;%PATH%"
where node.exe >nul 2>&1
if errorlevel 1 (
    echo [错误] 找不到 Node.js，请安装 Node.js 20+ 并加入 PATH。
    goto :HOLD
)

echo ============================================================
echo   社团物资驿站
echo   校园社团物资借用与归还平台
if defined TC (
    echo   工具链: %TC%
) else (
    echo   工具链: 未找到，使用内存数据库演示模式
)
echo ============================================================
echo.
echo [1/5] JDK 与 Node.js 就绪

set "MODE=MySQL"
set "PROFARGS="

if not defined TC goto :DEMO
if not defined MYSQLCLI goto :DEMO
if not exist "%TC%\mysql\bin\mysqld.exe" goto :DEMO

call :PORT_BUSY %MY_PORT%
if not errorlevel 1 goto :MYSQL_OK
echo [2/5] 正在启动 MySQL（会弹出一个最小化窗口，请不要关闭）...
start "MySQL 8 (%MY_PORT%)" /min "%~dp0start-mysql.cmd"
set /a W=0
:WAIT_MYSQL
call :PORT_BUSY %MY_PORT%
if not errorlevel 1 goto :MYSQL_OK
ping -n 2 127.0.0.1 >nul
set /a W+=1
if %W% lss 45 goto :WAIT_MYSQL
echo [警告] MySQL 90 秒内未就绪，自动切换内存数据库演示模式。
goto :DEMO

:MYSQL_OK
echo [2/5] MySQL 已就绪：127.0.0.1:%MY_PORT%

"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %MY_PORT% -e "SELECT 1;" >nul 2>&1
if not errorlevel 1 goto :PASS_OK
"%MYSQLCLI%" -u root --protocol=TCP -h 127.0.0.1 -P %MY_PORT% -e "SELECT 1;" >nul 2>&1
if errorlevel 1 goto :DEMO
"%MYSQLCLI%" -u root --protocol=TCP -h 127.0.0.1 -P %MY_PORT% -e "ALTER USER 'root'@'localhost' IDENTIFIED BY '%DB_PASS%';" >nul 2>&1
:PASS_OK

"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %MY_PORT% -e "USE %DB_NAME%; SELECT 1;" >nul 2>&1
if not errorlevel 1 goto :DB_OK
echo [3/5] 首次运行：创建数据库并导入演示数据...
"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %MY_PORT% --default-character-set=utf8mb4 < "%ROOT%\sql\schema.sql"
if errorlevel 1 goto :DEMO
"%MYSQLCLI%" -u root -p%DB_PASS% --protocol=TCP -h 127.0.0.1 -P %MY_PORT% --default-character-set=utf8mb4 < "%ROOT%\sql\test-data.sql" >nul 2>&1
:DB_OK
echo [3/5] 数据库已就绪（MySQL，数据会保留）
goto :START_BACKEND

:DEMO
set "MODE=内存数据库（演示模式）"
set "PROFARGS=--spring.profiles.active=demo"
echo [2/5] 未找到可用 MySQL，使用 H2 内存数据库演示模式
echo [3/5] 演示数据会在启动时自动生成（重启后重置）

:START_BACKEND
if not exist "%JAR%" (
    if not defined MVN (
        echo [错误] 找不到后端 JAR，也未找到 Maven，无法启动。
        goto :HOLD
    )
    echo [4/5] 正在构建后端（首次需要下载依赖）...
    pushd "%ROOT%\backend"
    call "%MVN%" --batch-mode --no-transfer-progress -DskipTests package
    popd
    if not exist "%JAR%" (
        echo [错误] 后端构建失败，请查看上方输出。
        goto :HOLD
    )
)
call :HTTP_READY 8080
if not errorlevel 1 (
    echo [4/5] 后端已经在运行
) else (
    echo [4/5] 正在启动后端...
    start "社团物资驿站后端 (8080)" /min "%JAVA%" -jar "%JAR%" %PROFARGS%
    call :WAIT_HTTP 8080 60
    if errorlevel 1 (
        echo [错误] 后端 120 秒内未就绪，请查看“社团物资驿站后端”窗口。
        goto :HOLD
    )
)
echo       后端已就绪：http://localhost:8080

if not exist "%ROOT%\frontend\node_modules" (
    echo [5/5] 正在安装前端依赖（首次约 1-4 分钟）...
    pushd "%ROOT%\frontend"
    call npm.cmd install --no-audit --no-fund
    popd
    if not exist "%ROOT%\frontend\node_modules" (
        echo [错误] 前端依赖安装失败，请检查网络后重试。
        goto :HOLD
    )
)
call :HTTP_READY 5173
if not errorlevel 1 (
    echo [5/5] 前端已经在运行
) else (
    echo [5/5] 正在启动前端...
    start "社团物资驿站前端 (5173)" /D "%ROOT%\frontend" /min cmd /c "npm.cmd run dev -- --host 127.0.0.1"
    call :WAIT_HTTP 5173 60
    if errorlevel 1 (
        echo [错误] 前端 120 秒内未就绪，请查看“社团物资驿站前端”窗口。
        goto :HOLD
    )
)

echo ============================================================
echo   启动完成！正在打开浏览器：http://localhost:5173
echo   登录账号：tl / zhangsan / lisi（密码均为 123456）
echo ------------------------------------------------------------
echo   当前数据模式：%MODE%
echo   关闭“社团物资驿站后端”窗口 = 停止后端
echo   关闭“社团物资驿站前端”窗口 = 停止前端
echo ============================================================
start "" http://localhost:5173
goto :HOLD

rem ---------------- 子程序 ----------------
:HTTP_READY
where curl.exe >nul 2>&1
if errorlevel 1 (
    call :PORT_BUSY %~1
    exit /b %errorlevel%
)
curl.exe -s -o nul -m 2 http://127.0.0.1:%~1/ >nul 2>&1
if not errorlevel 1 exit /b 0
exit /b 1

:WAIT_HTTP
set /a A=0
:WAIT_HTTP_LOOP
call :HTTP_READY %~1
if not errorlevel 1 exit /b 0
ping -n 2 127.0.0.1 >nul
set /a A+=1
if %A% lss %~2 goto :WAIT_HTTP_LOOP
exit /b 1

:PORT_BUSY
netstat -ano | findstr /r /c:":%~1 .*LISTENING" >nul
if errorlevel 1 exit /b 1
exit /b 0

:STRIP_TC
if "%TC:~-1%"=="\" set "TC=%TC:~0,-1%"
exit /b 0

:HOLD
echo.
echo 窗口保持打开，可直接关闭。
pause
endlocal
exit /b 0
