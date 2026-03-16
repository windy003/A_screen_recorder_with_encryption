#!/usr/bin/env python3
"""
激活码生成工具
用法：python generate_activation_code.py <android_id>
示例：python generate_activation_code.py a1b2c3d4e5f6a7b8
"""

import hmac
import hashlib
import sys

# ⚠️ 密钥必须与 LicenseManager.kt 中的 SECRET_KEY 完全一致
SECRET_KEY = "MyApp$3cr3tK3y!AB2024ScreenRec@Z"  # ← 与 Kotlin 代码保持一致


def generate_code(android_id: str) -> str:
    key = SECRET_KEY.encode("utf-8")
    msg = android_id.encode("utf-8")
    digest = hmac.new(key, msg, hashlib.sha256).digest()
    hex_str = digest[:8].hex().upper()
    return f"{hex_str[0:4]}-{hex_str[4:8]}-{hex_str[8:12]}-{hex_str[12:16]}"


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("用法: python generate_activation_code.py <android_id>")
        sys.exit(1)

    android_id = sys.argv[1].strip()
    code = generate_code(android_id)
    print(f"Android ID : {android_id}")
    print(f"激活码     : {code}")
