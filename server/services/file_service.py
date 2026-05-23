import os
from datetime import datetime
from flask import send_file
from config import IMAGE_DIR, EXCEL_DIR

class FileService:
    @staticmethod
    def save_image(image_file, date_str: str) -> str:
        date_dir = os.path.join(IMAGE_DIR, date_str)
        os.makedirs(date_dir, exist_ok=True)

        timestamp = datetime.now().strftime('%H%M%S_%f')
        filename = f'{timestamp}.jpg'
        filepath = os.path.join(date_dir, filename)

        image_file.save(filepath)

        return f'{date_str}/{filename}'

    @staticmethod
    def get_image_path(relative_path: str) -> str:
        return os.path.join(IMAGE_DIR, relative_path)

    @staticmethod
    def image_exists(relative_path: str) -> bool:
        full_path = FileService.get_image_path(relative_path)
        return os.path.exists(full_path)

    @staticmethod
    def get_excel_path(date_str: str) -> str:
        return os.path.join(EXCEL_DIR, f'{date_str}.xlsx')
