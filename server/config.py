import os

BASE_DIR = os.path.dirname(os.path.abspath(__file__))

HOST = '0.0.0.0'
PORT = 5000
DEBUG = False

DATA_DIR = os.path.join(BASE_DIR, 'data')
DATABASE_PATH = os.path.join(DATA_DIR, 'database.db')
EXCEL_DIR = os.path.join(DATA_DIR, 'excels')
IMAGE_DIR = os.path.join(DATA_DIR, 'images')

SERVICE_NAME = 'ScanImport Server'
SERVICE_TYPE = '_scanimport._tcp.local.'

MAX_CONTENT_LENGTH = 16 * 1024 * 1024
