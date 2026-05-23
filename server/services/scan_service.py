from datetime import datetime
from typing import List, Optional
from models.database import get_db_cursor
from models.schemas import ScanRecord

class ScanService:
    @staticmethod
    def create_record(qr_content: str, image_path: Optional[str], scan_time: datetime,
                      device_id: Optional[str] = None) -> int:
        upload_time = datetime.now()
        date_group = scan_time.strftime('%Y-%m-%d')

        with get_db_cursor() as cursor:
            cursor.execute('''
                INSERT INTO scan_records (qr_content, image_path, scan_time, upload_time, device_id, date_group)
                VALUES (?, ?, ?, ?, ?, ?)
            ''', (qr_content, image_path, scan_time.isoformat(), upload_time.isoformat(), device_id, date_group))
            return cursor.lastrowid

    @staticmethod
    def get_records_by_date(date_str: str, page: int = 1, page_size: int = 20) -> tuple:
        offset = (page - 1) * page_size

        with get_db_cursor() as cursor:
            cursor.execute('''
                SELECT * FROM scan_records
                WHERE date_group = ?
                ORDER BY scan_time DESC
                LIMIT ? OFFSET ?
            ''', (date_str, page_size, offset))
            rows = cursor.fetchall()
            records = [ScanRecord.from_row(row) for row in rows]

            cursor.execute('SELECT COUNT(*) FROM scan_records WHERE date_group = ?', (date_str,))
            total = cursor.fetchone()[0]

        return records, total

    @staticmethod
    def search_records(keyword: str, page: int = 1, page_size: int = 20) -> tuple:
        offset = (page - 1) * page_size
        search_pattern = f'%{keyword}%'

        with get_db_cursor() as cursor:
            cursor.execute('''
                SELECT * FROM scan_records
                WHERE qr_content LIKE ?
                ORDER BY scan_time DESC
                LIMIT ? OFFSET ?
            ''', (search_pattern, page_size, offset))
            rows = cursor.fetchall()
            records = [ScanRecord.from_row(row) for row in rows]

            cursor.execute('SELECT COUNT(*) FROM scan_records WHERE qr_content LIKE ?', (search_pattern,))
            total = cursor.fetchone()[0]

        return records, total

    @staticmethod
    def get_available_dates() -> List[str]:
        with get_db_cursor() as cursor:
            cursor.execute('''
                SELECT DISTINCT date_group FROM scan_records
                ORDER BY date_group DESC
            ''')
            return [row[0] for row in cursor.fetchall()]

    @staticmethod
    def get_records_by_date_for_excel(date_str: str) -> List[ScanRecord]:
        with get_db_cursor() as cursor:
            cursor.execute('''
                SELECT * FROM scan_records
                WHERE date_group = ?
                ORDER BY scan_time ASC
            ''', (date_str,))
            rows = cursor.fetchall()
            return [ScanRecord.from_row(row) for row in rows]
