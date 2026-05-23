@echo off
chcp 65001 >nul
echo ========================================
echo    ScanImport Server 一键部署启动
echo ========================================
echo.

:: Check Python
python --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Python，请先安装Python 3.10+
    echo 下载地址: https://www.python.org/downloads/
    pause
    exit /b 1
)

:: Change to script directory
cd /d "%~dp0"

:: Create virtual environment
if not exist "venv" (
    echo [1/4] 创建虚拟环境...
    python -m venv venv
    if errorlevel 1 (
        echo [错误] 创建虚拟环境失败
        pause
        exit /b 1
    )
)

:: Activate virtual environment
echo [2/4] 激活虚拟环境...
call venv\Scripts\activate.bat

:: Install dependencies
echo [3/4] 安装依赖...
pip install -r requirements.txt -q
if errorlevel 1 (
    echo [错误] 安装依赖失败
    pause
    exit /b 1
)

:: Initialize database
echo [4/4] 初始化数据库...
python init_db.py
if errorlevel 1 (
    echo [错误] 数据库初始化失败
    pause
    exit /b 1
)

echo.
echo ========================================
echo    服务启动中...
echo    按 Ctrl+C 停止服务
echo ========================================
echo.

:: Start server
python app.py

pause
