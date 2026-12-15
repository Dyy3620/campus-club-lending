@echo off
chcp 936 >nul
setlocal EnableExtensions
title MySQL 8

set "TC="
if defined TOOLCHAIN if exist "%TOOLCHAIN%\mysql\bin\mysqld.exe" set "TC=%TOOLCHAIN%"
if not defined TC if exist "%~dp0.toolchain\mysql\bin\mysqld.exe" set "TC=%~dp0.toolchain"
if not defined TC if exist "%~dp0..\.toolchain\mysql\bin\mysqld.exe" set "TC=%~dp0..\.toolchain"
if not defined TC if exist "D:\2\.toolchain\mysql\bin\mysqld.exe" set "TC=D:\2\.toolchain"
if defined TC call :STRIP_TC

if not defined TC (
    echo [错误] 找不到 .toolchain（MySQL 工具链）目录
    goto :HOLD
)

rem ---- 路径检查：含中文/空格/全角字符时 MySQL 可能读不到数据目录 ----
echo %TC%| findstr /r /c:"^[A-Za-z]:[/\\][A-Za-z0-9_.\\/-]*$" >nul
if errorlevel 1 (
    echo ============================================================
    echo [重要] 当前路径包含中文、空格或特殊字符：
    echo        %TC%
    echo        MySQL 在这种路径下可能读不到数据目录而启动失败。
    echo        请把整个文件夹移到纯英文路径，例如： D:\campus\
    echo        然后再双击本脚本。
    echo ============================================================
    echo.
)

rem ---- 目录可写性检查：Maven/MySQL 都需要在工程目录里写文件 ----
> "%~dp0.__wtest" echo ok 2>nul
if not exist "%~dp0.__wtest" (
    echo ============================================================
    echo [错误] 当前目录无法写入：
    echo        %~dp0
    echo   这通常是因为在“受限环境/沙箱”里运行了本脚本。
    echo   处理办法：在“资源管理器”里直接双击本脚本（用你自己的权限运行），
    echo             或把整个工程移动到可写目录，例如 D:\2\ 或 D:\campus\ 后重试。
    echo ============================================================
    goto :HOLD
)
del "%~dp0.__wtest" >nul 2>&1

set "MYSQLD=%TC%\mysql\bin\mysqld.exe"
set "DATADIR=%TC%\mysql-data"
if defined DSH_DATADIR set "DATADIR=%DSH_DATADIR%"
set "ERRLOG=%DATADIR%\error.log"
set "PORT=3306"
set "TMPDIR=%TC%\mysql-tmp"
if defined DSH_TMPDIR set "TMPDIR=%DSH_TMPDIR%"
if not exist "%TMPDIR%" mkdir "%TMPDIR%"
set "TMP=%TMPDIR%"
set "TEMP=%TMPDIR%"

echo ============================================================
echo   MySQL 8（端口 %PORT%）
echo   工具链  : %TC%
echo   数据目录: %DATADIR%
echo   关闭本窗口 = 停止 MySQL
echo ============================================================
echo.

if not exist "%MYSQLD%" (
    echo [错误] 找不到 %MYSQLD%
    goto :HOLD
)

netstat -ano | findstr /r /c:":%PORT% .*LISTENING" >nul
if not errorlevel 1 (
    echo [提示] MySQL 已经在运行（127.0.0.1:%PORT%），无需重复启动。
    goto :HOLD
)

if not exist "%DATADIR%" mkdir "%DATADIR%"

if not exist "%DATADIR%\mysql" (
    echo [初始化] 首次运行，正在创建数据目录（约 10 秒）...
    "%MYSQLD%" --no-defaults --basedir="%TC%\mysql" --datadir="%DATADIR%" --initialize-insecure --log-error="%ERRLOG%" --tmpdir="%TMPDIR%"
    if not exist "%DATADIR%\mysql" (
        echo [错误] 初始化失败，日志末尾：
        call :SHOWLOG
        goto :HOLD
    )
    echo [初始化] 完成
    echo.
)

echo [启动] MySQL 前台运行中；出现 "ready for connections" 即成功。
echo        本窗口不要关闭；关闭 = 停止 MySQL。
echo.
"%MYSQLD%" --no-defaults --basedir="%TC%\mysql" --datadir="%DATADIR%" --port=%PORT% --bind-address=127.0.0.1 --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci --max-connections=200 --sql-mode=STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION --tmpdir="%TMPDIR%" --console

echo.
echo ============================================================
echo   MySQL 已退出。日志末尾（%ERRLOG%）：
echo ------------------------------------------------------------
call :SHOWLOG
echo ------------------------------------------------------------
echo   [端口 %PORT%]
netstat -ano | findstr ":%PORT%"
echo ------------------------------------------------------------
echo   若日志出现 "Failed to set datadir" 或路径被截断 —— 说明目录名有中文/空格，
echo   请把整个文件夹移到 D:\campus 这类纯英文路径再试。
echo ============================================================
goto :HOLD

:STRIP_TC
if "%TC:~-1%"=="\" set "TC=%TC:~0,-1%"
exit /b 0

:SHOWLOG
set "DSHLOG=%ERRLOG%"
powershell -NoProfile -Command "if (Test-Path $env:DSHLOG) { Get-Content $env:DSHLOG -Tail 25 } else { Write-Output '  (没有生成错误日志)' }" 2>nul
exit /b 0

:HOLD
echo.
echo 窗口保持打开，可直接关闭。
pause
endlocal
exit /b 0
