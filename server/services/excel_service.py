import os
from openpyxl import Workbook
from datetime import datetime
from typing import List
from models.schemas import ScanRecord
from services.scan_service import ScanService
from services.file_service import FileService
from config import EXCEL_DIR

class ExcelService:
    @staticmethod
    def generate_excel(date_str: str) -> str:
        records = ScanService.get_records_by_date_for_excel(date_str)

        wb = Workbook()
        ws = wb.active
        ws.title = date_str

        headers = ['序号', '二维码内容', '扫描时间', '上传时间', '图片路径', '设备ID']
        ws.append(headers)

        for idx, record in enumerate(records, 1):
            ws.append([
                idx,
                record.qr_content,
                record.scan_time.strftime('%Y-%m-%d %H:%M:%S') if record.scan_time else '',
                record.upload_time.strftime('%Y-%m-%d %H:%M:%S') if record.upload_time else '',
                record.image_path or '',
                record.device_id or ''
            ])

        for column in ws.columns:
            max_length = 0
            column_letter = column[0].column_letter
            for cell in column:
                try:
                    if len(str(cell.value)) > max_length:
                        max_length = len(str(cell.value))
                except:
                    pass
            adjusted_width = min(max_length + 2, 50)
            ws.column_dimensions[column_letter].width = adjusted_width

        os.makedirs(EXCEL_DIR, exist_ok=True)
        filepath = FileService.get_excel_path(date_str)
        wb.save(filepath)

        return filepath

    @staticmethod
    def get_or_generate_excel(date_str: str) -> str:
        filepath = FileService.get_excel_path(date_str)
        if not os.path.exists(filepath):
            return ExcelService.generate_excel(date_str)
        return filepath
