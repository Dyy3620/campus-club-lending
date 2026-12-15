@echo off
chcp 936 >nul
setlocal EnableExtensions
title 停止社团物资驿站相关服务

echo ============================================================
echo   停止项目（8080）、前端（5173）与 MySQL（3306）
echo ============================================================
echo.

call :KILL 8080 "后端服务"
call :KILL 5173 "前端开发服务"
call :KILL 3306 "MySQL"

echo.
echo 已尝试停止以上服务，可重新双击 run.cmd 启动。
echo.
pause
endlocal
exit /b 0

:KILL
set "PID="
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r /c:":%~1 .*LISTENING"') do set "PID=%%p"
if not defined PID (
    echo [提示] 端口 %~1 未被占用，%~2 可能未运行。
    exit /b 0
)
echo [停止] %~2（端口 %~1，PID %PID%）
taskkill /F /PID %PID% >nul 2>&1
ping -n 3 127.0.0.1 >nul
netstat -ano | findstr /r /c:":%~1 .*LISTENING" >nul
if errorlevel 1 (
    echo [完成] %~2 已停止
) else (
    echo [失败] %~2 仍在运行，请手动关闭对应窗口或稍后重试
)
exit /b 0
