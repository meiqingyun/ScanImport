import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from flask import Flask
from flask_cors import CORS
from api.scan import scan_bp
from api.export import export_bp
from services.discovery_service import DiscoveryService
import config

def create_app():
    app = Flask(__name__)
    app.config['MAX_CONTENT_LENGTH'] = config.MAX_CONTENT_LENGTH

    CORS(app)

    app.register_blueprint(scan_bp, url_prefix='/api/v1')
    app.register_blueprint(export_bp, url_prefix='/api/v1/export')

    return app

if __name__ == '__main__':
    from init_db import init_database
    init_database()

    app = create_app()

    discovery = DiscoveryService(config.PORT)
    discovery.register()

    print(f'\n{"="*50}')
    print(f'  ScanImport Server Started')
    print(f'  Local: http://127.0.0.1:{config.PORT}')
    print(f'  Network: http://<your-ip>:{config.PORT}')
    print(f'{"="*50}\n')

    try:
        app.run(host=config.HOST, port=config.PORT, debug=config.DEBUG)
    finally:
        discovery.unregister()
