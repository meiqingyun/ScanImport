from dataclasses import dataclass
from datetime import datetime
from typing import Optional

@dataclass
class ScanRecord:
    id: Optional[int]
    qr_content: str
    image_path: Optional[str]
    scan_time: datetime
    upload_time: datetime
    device_id: Optional[str]
    date_group: str

    @staticmethod
    def from_row(row) -> 'ScanRecord':
        return ScanRecord(
            id=row['id'],
            qr_content=row['qr_content'],
            image_path=row['image_path'],
            scan_time=datetime.fromisoformat(row['scan_time']) if row['scan_time'] else None,
            upload_time=datetime.fromisoformat(row['upload_time']) if row['upload_time'] else None,
            device_id=row['device_id'],
            date_group=row['date_group']
        )

    def to_dict(self):
        return {
            'id': self.id,
            'qrContent': self.qr_content,
            'imagePath': self.image_path,
            'scanTime': self.scan_time.isoformat() if self.scan_time else None,
            'uploadTime': self.upload_time.isoformat() if self.upload_time else None,
            'deviceId': self.device_id,
            'dateGroup': self.date_group
        }
