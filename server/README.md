# ScanImport Server

扫码上传系统的服务端组件。

## 快速开始

### Windows 用户

双击运行 `start.bat` 即可自动安装依赖并启动服务。

### 手动启动

```bash
# 创建虚拟环境
python -m venv venv

# 激活虚拟环境
# Windows:
venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

# 安装依赖
pip install -r requirements.txt

# 初始化数据库
python init_db.py

# 启动服务
python app.py
```

## API 接口

| 接口 | 方法 | 描述 |
|------|------|------|
| `/api/v1/server/info` | GET | 获取服务器信息 |
| `/api/v1/upload` | POST | 上传扫码数据 |
| `/api/v1/history` | GET | 按日期查询记录 |
| `/api/v1/history/dates` | GET | 获取有记录的日期列表 |
| `/api/v1/search` | GET | 关键字搜索 |
| `/api/v1/export/excel` | GET | 下载Excel文件 |

## 数据存储

- 数据库: `data/database.db` (SQLite)
- Excel文件: `data/excels/`
- 图片文件: `data/images/`

## 配置

编辑 `config.py` 文件可以修改：
- 服务端口 (默认 5000)
- 服务名称
- 数据存储路径
