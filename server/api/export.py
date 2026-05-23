from flask import Blueprint, request, send_file
from utils.response import success, error
from services.excel_service import ExcelService
from services.file_service import FileService
from config import IMAGE_DIR

export_bp = Blueprint('export', __name__)

@export_bp.route('/excel', methods=['GET'])
def download_excel():
    try:
        date_str = request.args.get('date')
        if not date_str:
            return error(400, '日期参数不能为空')

        filepath = ExcelService.get_or_generate_excel(date_str)

        return send_file(
            filepath,
            as_attachment=True,
            download_name=f'scan_records_{date_str}.xlsx',
            mimetype='application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
        )

    except Exception as e:
        return error(500, f'导出失败: {str(e)}')

@export_bp.route('/images/<path:relative_path>', methods=['GET'])
def download_image(relative_path):
    try:
        full_path = FileService.get_image_path(relative_path)

        if not FileService.image_exists(relative_path):
            return error(404, '图片不存在')

        return send_file(full_path, mimetype='image/jpeg')

    except Exception as e:
        return error(500, f'下载失败: {str(e)}')
