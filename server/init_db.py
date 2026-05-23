import sqlite3
import os
from config import DATABASE_PATH, DATA_DIR, EXCEL_DIR, IMAGE_DIR

def init_database():
    os.makedirs(DATA_DIR, exist_ok=True)
    os.makedirs(EXCEL_DIR, exist_ok=True)
    os.makedirs(IMAGE_DIR, exist_ok=True)

    conn = sqlite3.connect(DATABASE_PATH)
    cursor = conn.cursor()

    cursor.execute('''
        CREATE TABLE IF NOT EXISTS scan_records (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            qr_content TEXT NOT NULL,
            image_path TEXT,
            scan_time DATETIME NOT NULL,
            upload_time DATETIME NOT NULL,
            device_id TEXT,
            date_group DATE NOT NULL,
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP
        )
    ''')

    cursor.execute('CREATE INDEX IF NOT EXISTS idx_date_group ON scan_records(date_group)')
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_qr_content ON scan_records(qr_content)')
    cursor.execute('CREATE INDEX IF NOT EXISTS idx_scan_time ON scan_records(scan_time)')

    conn.commit()
    conn.close()
    print('Database initialized successfully!')

if __name__ == '__main__':
    init_database()
