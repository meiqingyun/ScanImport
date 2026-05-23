import socket
import threading
from zeroconf import ServiceInfo, Zeroconf
from config import SERVICE_NAME, SERVICE_TYPE, PORT

class DiscoveryService:
    def __init__(self, port: int = PORT):
        self.port = port
        self.zeroconf = None
        self.service_info = None
        self._running = False

    def _get_local_ip(self) -> str:
        try:
            s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
            s.connect(("8.8.8.8", 80))
            ip = s.getsockname()[0]
            s.close()
            return ip
        except Exception:
            return "127.0.0.1"

    def register(self):
        local_ip = self._get_local_ip()

        self.service_info = ServiceInfo(
            SERVICE_TYPE,
            f"{SERVICE_NAME}.{SERVICE_TYPE}",
            addresses=[socket.inet_aton(local_ip)],
            port=self.port,
            properties={
                "version": "1.0.0",
                "name": SERVICE_NAME
            }
        )

        self.zeroconf = Zeroconf()
        self.zeroconf.register_service(self.service_info)
        self._running = True
        print(f"mDNS service registered: {SERVICE_NAME} at {local_ip}:{self.port}")

    def unregister(self):
        if self.zeroconf and self._running:
            self.zeroconf.unregister_service(self.service_info)
            self.zeroconf.close()
            self._running = False
            print("mDNS service unregistered")
