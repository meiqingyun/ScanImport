from flask import Blueprint, request, jsonify
from datetime import datetime
from utils.response import success, error
from services.scan_service import ScanService
from services.file_service import FileService
from config import SERVICE_NAME, PORT

scan_bp = Blueprint('scan', __name__)

@scan_bp.route('/server/info', methods=['GET'])
def server_info():
    return success({
        'serverName': SERVICE_NAME,
        'version': '1.0.0',
        'port': PORT,
        'capabilities': ['scan_upload', 'history', 'search', 'export']
    })

@scan_bp.route('/upload', methods=['POST'])
def upload():
    try:
        qr_content = request.form.get('content')
        if not qr_content:
            return error(400, '二维码内容不能为空')

        scan_time_str = request.form.get('scanTime')
        if scan_time_str:
            scan_time = datetime.fromisoformat(scan_time_str.replace('Z', '+00:00'))
        else:
            scan_time = datetime.now()

        device_id = request.form.get('deviceId')

        image_path = None
        if 'image' in request.files:
            image_file = request.files['image']
            if image_file.filename:
                date_str = scan_time.strftime('%Y-%m-%d')
                image_path = FileService.save_image(image_file, date_str)

        record_id = ScanService.create_record(
            qr_content=qr_content,
            image_path=image_path,
            scan_time=scan_time,
            device_id=device_id
        )

        return success({
            'recordId': record_id,
            'scanTime': scan_time.isoformat(),
            'imageSaved': image_path is not None
        }, '上传成功')

    except Exception as e:
        return error(500, f'上传失败: {str(e)}')

@scan_bp.route('/history', methods=['GET'])
def get_history():
    try:
        date_str = request.args.get('date')
        if not date_str:
            return error(400, '日期参数不能为空')

        page = int(request.args.get('page', 1))
        page_size = int(request.args.get('pageSize', 20))

        records, total = ScanService.get_records_by_date(date_str, page, page_size)

        return success({
            'records': [r.to_dict() for r in records],
            'total': total,
            'page': page,
            'pageSize': page_size
        })

    except Exception as e:
        return error(500, f'查询失败: {str(e)}')

@scan_bp.route('/history/dates', methods=['GET'])
def get_dates():
    try:
        dates = ScanService.get_available_dates()
        return success({'dates': dates})
    except Exception as e:
        return error(500, f'查询失败: {str(e)}')

@scan_bp.route('/search', methods=['GET'])
def search():
    try:
        keyword = request.args.get('keyword')
        if not keyword:
            return error(400, '搜索关键字不能为空')

        page = int(request.args.get('page', 1))
        page_size = int(request.args.get('pageSize', 20))

        records, total = ScanService.search_records(keyword, page, page_size)

        return success({
            'records': [r.to_dict() for r in records],
            'total': total,
            'keyword': keyword,
            'page': page,
            'pageSize': page_size
        })

    except Exception as e:
        return error(500, f'搜索失败: {str(e)}')
