import hashlib
import hmac
import json
from http.server import BaseHTTPRequestHandler, HTTPServer


HOST = "127.0.0.1"
PORT = 18080
ACCESS_KEY = "F8BBA842ECF85"
SECRET_KEY = "K951B6PE1waDMi640xX08PD3vg6EkVlz"


def hmac_sha256(raw_value: str) -> str:
    return hmac.new(SECRET_KEY.encode("utf-8"), raw_value.encode("utf-8"), hashlib.sha256).hexdigest()


class MockMomoHandler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/create":
            self.send_error(404)
            return

        length = int(self.headers.get("Content-Length", "0"))
        raw_body = self.rfile.read(length).decode("utf-8")
        body = json.loads(raw_body or "{}")

        response = {
            "partnerCode": body.get("partnerCode", "MOMO"),
            "requestId": body.get("requestId", ""),
            "orderId": body.get("orderId", ""),
            "amount": body.get("amount", 0),
            "resultCode": 0,
            "message": "Mock MoMo create success",
            "payUrl": f"http://{HOST}:{PORT}/pay/{body.get('orderId', '')}",
            "deeplink": f"momo://pay?orderId={body.get('orderId', '')}",
            "qrCodeUrl": f"http://{HOST}:{PORT}/qr/{body.get('orderId', '')}",
        }

        encoded = json.dumps(response).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(encoded)))
        self.end_headers()
        self.wfile.write(encoded)

    def log_message(self, format, *args):
        return


if __name__ == "__main__":
    server = HTTPServer((HOST, PORT), MockMomoHandler)
    server.serve_forever()
