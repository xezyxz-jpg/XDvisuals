from __future__ import annotations

import os
import sys
import subprocess
import threading
import urllib.request
import zipfile
import io
import json
from pathlib import Path

import minecraft_launcher_lib
from PySide6.QtCore import QObject, Signal, QThread
from PySide6.QtGui import QFont
from PySide6.QtWidgets import (
    QApplication, QComboBox, QDialog, QDialogButtonBox, QHBoxLayout,
    QLabel, QLineEdit, QMainWindow, QMessageBox, QPushButton,
    QProgressBar, QTextEdit, QVBoxLayout, QWidget, QInputDialog
)

APP_NAME = "XDvisuals Loader"
OWNER = "xezyxz-jpg"
REPO = "XDvisuals"
GAME_VERSION = "1.21.4"
GAME_DIR = Path(os.getenv("APPDATA", str(Path.home()))) / ".xdvisuals"
REDIRECT_URI = "http://localhost"


class Worker(QObject):
    progress = Signal(int, str)
    done = Signal(str)
    failed = Signal(str)

    def __init__(self, action: str, username: str = "", login_data: dict | None = None):
        super().__init__()
        self.action = action
        self.username = username
        self.login_data = login_data

    def run(self):
        try:
            if self.action == "install":
                self.install_game()
            elif self.action == "launch":
                self.launch_game()
        except Exception as exc:
            self.failed.emit(f"{type(exc).__name__}: {exc}")

    def callback(self):
        def status(value):
            self.progress.emit(-1, str(value))
        def maximum(value):
            self._maximum = max(int(value), 1)
        def progress(value):
            current = int(value)
            maximum = getattr(self, "_maximum", 100)
            self.progress.emit(min(100, int(current * 100 / maximum)), "Загрузка файлов Minecraft и Fabric…")
        return {"setStatus": status, "setMax": maximum, "setProgress": progress}

    def install_game(self):
        GAME_DIR.mkdir(parents=True, exist_ok=True)
        self.progress.emit(0, "Проверяем и устанавливаем Minecraft…")
        minecraft_launcher_lib.install.install_minecraft_version(
            GAME_VERSION, str(GAME_DIR), callback=self.callback()
        )
        self.progress.emit(65, "Устанавливаем Fabric…")
        minecraft_launcher_lib.fabric.install_fabric(
            GAME_VERSION, str(GAME_DIR), callback=self.callback()
        )
        self.progress.emit(85, "Загружаем XDvisuals…")
        self.install_mod()
        self.progress.emit(100, "Готово: Minecraft + Fabric + XDvisuals установлены.")
        self.done.emit("Установка завершена. Теперь можно войти в Microsoft-аккаунт и нажать «Играть».")

    def install_mod(self):
        mods_dir = GAME_DIR / "mods"
        mods_dir.mkdir(parents=True, exist_ok=True)
        api = f"https://api.github.com/repos/{OWNER}/{REPO}/releases/latest"
        request = urllib.request.Request(api, headers={"User-Agent": "XDvisuals-Loader"})
        with urllib.request.urlopen(request, timeout=30) as response:
            import json
            release = json.loads(response.read().decode("utf-8"))
        assets = release.get("assets", [])
        asset = next((a for a in assets if a["name"].lower().endswith(".jar") and "xdvisuals" in a["name"].lower() and "sources" not in a["name"].lower()), None)
        if asset is None:
            raise RuntimeError("В последнем GitHub Release пока нет JAR-файла XDvisuals. Сначала нужно опубликовать релиз мода.")
        req = urllib.request.Request(asset["browser_download_url"], headers={"User-Agent": "XDvisuals-Loader"})
        with urllib.request.urlopen(req, timeout=60) as response:
            data = response.read()
        if not data.startswith(b"PK"):
            raise RuntimeError("Скачанный файл не похож на корректный JAR.")
        target = mods_dir / "xdvisuals.jar"
        target.write_bytes(data)

        # The mod is compiled against Fabric API, so install a compatible Fabric API build too.
        import json
        from urllib.parse import urlencode
        params = urlencode({"game_versions": json.dumps([GAME_VERSION]), "loaders": json.dumps(["fabric"])})
        fabric_api_url = "https://api.modrinth.com/v2/project/fabric-api/version?" + params
        fabric_request = urllib.request.Request(
            fabric_api_url,
            headers={"User-Agent": "XDvisuals-Loader/1.0 (github.com/xezyxz-jpg/XDvisuals)"}
        )
        with urllib.request.urlopen(fabric_request, timeout=30) as response:
            fabric_versions = json.loads(response.read().decode("utf-8"))
        if not fabric_versions:
            raise RuntimeError("Modrinth не вернул совместимую версию Fabric API для Minecraft " + GAME_VERSION)
        fabric_file = next((f for f in fabric_versions[0].get("files", []) if f.get("primary")), None)
        if fabric_file is None:
            raise RuntimeError("Не найден основной JAR-файл Fabric API.")
        fabric_req = urllib.request.Request(
            fabric_file["url"],
            headers={"User-Agent": "XDvisuals-Loader/1.0 (github.com/xezyxz-jpg/XDvisuals)"}
        )
        with urllib.request.urlopen(fabric_req, timeout=60) as response:
            fabric_data = response.read()
        if not fabric_data.startswith(b"PK"):
            raise RuntimeError("Скачанный Fabric API повреждён.")
        (mods_dir / fabric_file["filename"]).write_bytes(fabric_data)

    def launch_game(self):
        if not self.login_data:
            raise RuntimeError("Сначала войдите в Microsoft-аккаунт.")
        self.progress.emit(0, "Проверяем файлы игры…")
        minecraft_launcher_lib.install.install_minecraft_version(GAME_VERSION, str(GAME_DIR), callback=self.callback())
        fabric_versions = minecraft_launcher_lib.utils.get_installed_versions(str(GAME_DIR))
        target = next((v["id"] for v in fabric_versions if v["id"].startswith("fabric-loader-") and v["id"].endswith("-" + GAME_VERSION)), None)
        if not target:
            minecraft_launcher_lib.fabric.install_fabric(GAME_VERSION, str(GAME_DIR), callback=self.callback())
            fabric_versions = minecraft_launcher_lib.utils.get_installed_versions(str(GAME_DIR))
            target = next((v["id"] for v in fabric_versions if v["id"].startswith("fabric-loader-") and v["id"].endswith("-" + GAME_VERSION)), None)
        if not target:
            raise RuntimeError("Не удалось найти установленный профиль Fabric.")
        if not (GAME_DIR / "mods" / "xdvisuals.jar").exists():
            self.progress.emit(90, "XDvisuals не найден — устанавливаем мод…")
            self.install_mod()
        options = {
            "username": self.login_data["name"],
            "uuid": self.login_data["id"],
            "token": self.login_data["access_token"],
            "gameDirectory": str(GAME_DIR),
        }
        command = minecraft_launcher_lib.command.get_minecraft_command(target, str(GAME_DIR), options)
        self.progress.emit(100, "Запускаем Minecraft с XDvisuals…")
        subprocess.Popen(command, cwd=str(GAME_DIR))
        self.done.emit("Minecraft запущен. XDvisuals загружен из папки mods.")


class LoginDialog(QDialog):
    def __init__(self, parent=None):
        super().__init__(parent)
        self.setWindowTitle("Вход в Microsoft")
        self.setMinimumWidth(470)
        layout = QVBoxLayout(self)
        layout.addWidget(QLabel("Вставь сюда полный URL, на который перенаправит браузер после входа."))
        self.url = QLineEdit()
        self.url.setPlaceholderText("http://localhost/?code=…&state=…")
        layout.addWidget(self.url)
        buttons = QDialogButtonBox(QDialogButtonBox.StandardButton.Ok | QDialogButtonBox.StandardButton.Cancel)
        buttons.accepted.connect(self.accept)
        buttons.rejected.connect(self.reject)
        layout.addWidget(buttons)


class MainWindow(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle(APP_NAME)
        self.setMinimumSize(720, 520)
        self.login_data = None
        self.thread = None
        self.worker = None

        root = QWidget()
        layout = QVBoxLayout(root)
        layout.setContentsMargins(34, 28, 34, 28)
        layout.setSpacing(16)

        header = QHBoxLayout()
        logo = QLabel("XD")
        logo.setObjectName("logo")
        title_box = QVBoxLayout()
        title = QLabel("XDvisuals Loader")
        title.setObjectName("title")
        subtitle = QLabel("Твой Minecraft. Уже с XDvisuals.")
        subtitle.setObjectName("muted")
        title_box.addWidget(title)
        title_box.addWidget(subtitle)
        header.addWidget(logo)
        header.addLayout(title_box)
        header.addStretch()
        self.account_label = QLabel("Аккаунт не подключён")
        self.account_label.setObjectName("muted")
        header.addWidget(self.account_label)
        layout.addLayout(header)

        card = QVBoxLayout()
        card.addWidget(QLabel("ВЕРСИЯ ИГРЫ"))
        self.version = QComboBox()
        self.version.addItem("Minecraft 1.21.4 · Fabric", GAME_VERSION)
        self.version.setEnabled(False)
        card.addWidget(self.version)
        info = QLabel("Отдельная папка игры • Fabric устанавливается автоматически • XDvisuals обновляется из GitHub Releases")
        info.setObjectName("muted")
        info.setWordWrap(True)
        card.addWidget(info)
        layout.addLayout(card)

        self.progress = QProgressBar()
        self.progress.setValue(0)
        layout.addWidget(self.progress)
        self.status = QLabel("Готов к установке.")
        self.status.setObjectName("muted")
        layout.addWidget(self.status)

        actions = QHBoxLayout()
        self.install_button = QPushButton("УСТАНОВИТЬ XDvisuals")
        self.install_button.clicked.connect(self.install)
        self.login_button = QPushButton("ВОЙТИ В MICROSOFT")
        self.login_button.clicked.connect(self.login)
        self.login_button.setObjectName("secondary")
        self.play_button = QPushButton("ИГРАТЬ")
        self.play_button.clicked.connect(self.play)
        self.play_button.setEnabled(False)
        actions.addWidget(self.install_button)
        actions.addWidget(self.login_button)
        actions.addWidget(self.play_button)
        layout.addLayout(actions)

        self.log = QTextEdit()
        self.log.setReadOnly(True)
        self.log.setPlaceholderText("Здесь будут отображаться установка, обновления и ошибки.")
        layout.addWidget(self.log, 1)
        self.setCentralWidget(root)
        self.setStyleSheet("""
            QMainWindow, QWidget { background: #101114; color: #f3f4f6; font-family: Segoe UI; font-size: 13px; }
            QLabel#logo { background: #f3f4f6; color: #101114; border-radius: 12px; font-size: 25px; font-weight: 900; min-width: 62px; max-width: 62px; min-height: 62px; qproperty-alignment: AlignCenter; }
            QLabel#title { font-size: 25px; font-weight: 800; }
            QLabel#muted { color: #9ca3af; }
            QPushButton { background: #f3f4f6; color: #111827; border: 0; border-radius: 9px; padding: 13px 16px; font-weight: 800; }
            QPushButton:hover { background: #d1d5db; }
            QPushButton:disabled { background: #34363d; color: #777b84; }
            QPushButton#secondary { background: #252830; color: #f3f4f6; }
            QComboBox, QLineEdit, QTextEdit { background: #1a1c22; border: 1px solid #30333b; border-radius: 8px; padding: 10px; }
            QProgressBar { background: #252830; border: 0; border-radius: 6px; height: 12px; text-align: center; }
            QProgressBar::chunk { background: #f3f4f6; border-radius: 6px; }
        """)

    def start_worker(self, action):
        self.set_busy(True)
        self.thread = QThread()
        self.worker = Worker(action, login_data=self.login_data)
        self.worker.moveToThread(self.thread)
        self.thread.started.connect(self.worker.run)
        self.worker.progress.connect(self.on_progress)
        self.worker.done.connect(self.on_done)
        self.worker.failed.connect(self.on_failed)
        self.worker.done.connect(self.thread.quit)
        self.worker.failed.connect(self.thread.quit)
        self.thread.finished.connect(self.thread.deleteLater)
        self.thread.start()

    def set_busy(self, busy):
        self.install_button.setEnabled(not busy)
        self.play_button.setEnabled(not busy and self.login_data is not None)
        self.login_button.setEnabled(not busy)

    def on_progress(self, value, message):
        if value >= 0:
            self.progress.setValue(value)
        self.status.setText(message)
        self.log.append(message)

    def on_done(self, message):
        self.status.setText(message)
        self.log.append(message)
        self.set_busy(False)
        self.play_button.setEnabled(self.login_data is not None)

    def on_failed(self, message):
        self.status.setText("Ошибка")
        self.log.append("ОШИБКА: " + message)
        self.set_busy(False)
        QMessageBox.critical(self, "XDvisuals Loader", message)

    def install(self):
        self.start_worker("install")

    def get_client_id(self):
        settings_file = GAME_DIR / "settings.json"
        client_id = os.getenv("XDVISUALS_AZURE_CLIENT_ID", "").strip()
        if not client_id and settings_file.exists():
            try:
                client_id = json.loads(settings_file.read_text(encoding="utf-8")).get("microsoft_client_id", "").strip()
            except Exception:
                client_id = ""
        if not client_id:
            client_id, accepted = QInputDialog.getText(
                self,
                "Настройка Microsoft",
                "Вставь Client ID зарегистрированного приложения Microsoft Entra (Public client):"
            )
            if not accepted or not client_id.strip():
                return ""
            client_id = client_id.strip()
            GAME_DIR.mkdir(parents=True, exist_ok=True)
            settings_file.write_text(
                json.dumps({"microsoft_client_id": client_id}, ensure_ascii=False, indent=2),
                encoding="utf-8"
            )
        return client_id

    def login(self):
        client_id = self.get_client_id()
        if not client_id:
            return
        try:
            login_url, state, verifier = minecraft_launcher_lib.microsoft_account.get_secure_login_data(client_id, REDIRECT_URI)
            import webbrowser
            webbrowser.open(login_url)
            dialog = LoginDialog(self)
            if dialog.exec() != QDialog.DialogCode.Accepted:
                return
            auth_code = minecraft_launcher_lib.microsoft_account.parse_auth_code_url(dialog.url.text().strip(), state)
            self.login_data = minecraft_launcher_lib.microsoft_account.complete_login(
                client_id, None, REDIRECT_URI, auth_code, verifier
            )
            self.account_label.setText("Аккаунт: " + self.login_data["name"])
            self.status.setText("Вход выполнен.")
            self.log.append("Вход Microsoft выполнен успешно.")
            self.play_button.setEnabled(True)
        except Exception as exc:
            QMessageBox.critical(self, "Ошибка входа", f"{type(exc).__name__}: {exc}")

    def play(self):
        self.start_worker("launch")


def main():
    app = QApplication(sys.argv)
    app.setFont(QFont("Segoe UI", 10))
    window = MainWindow()
    window.show()
    sys.exit(app.exec())


if __name__ == "__main__":
    main()
