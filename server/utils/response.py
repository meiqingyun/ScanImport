from typing import Any, Optional
from dataclasses import dataclass

@dataclass
class ApiResponse:
    code: int
    message: str
    data: Optional[Any] = None

    def to_dict(self):
        result = {
            'code': self.code,
            'message': self.message
        }
        if self.data is not None:
            result['data'] = self.data
        return result

def success(data: Any = None, message: str = 'success') -> dict:
    return ApiResponse(code=0, message=message, data=data).to_dict()

def error(code: int = 400, message: str = 'error', data: Any = None) -> dict:
    return ApiResponse(code=code, message=message, data=data).to_dict()
