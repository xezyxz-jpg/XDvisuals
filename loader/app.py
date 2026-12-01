from __future__ import annotations

import os
import sys
import subprocess
import threading
import urllib.request
import zipfile
import io
import json
import hashlib
import uuid as uuid_lib
from pathlib import Path

import minecraft_launcher_lib
from PySide6.QtCore import QObject, Signal, QThread, QPropertyAnimation, QEasingCurve, Qt
from PySide6.QtGui import QFont, QColor, QPixmap, QIcon
from PySide6.QtWidgets import (
    QApplication, QComboBox, QDialog, QDialogButtonBox, QHBoxLayout,
    QLabel, QLineEdit, QMainWindow, QMessageBox, QPushButton,
    QProgressBar, QTextEdit, QVBoxLayout, QWidget, QInputDialog, QFormLayout, QFileDialog,
    QGraphicsDropShadowEffect
)
from PySide6.QtCore import QSettings

APP_NAME = "XDvisuals Loader"
OWNER = "xezyxz-jpg"
REPO = "XDvisuals"
GAME_VERSION = "1.21.4"
GAME_DIR = Path(os.getenv("APPDATA", str(Path.home()))) / ".xdvisuals"
ELYBY_API = "https://authserver.ely.by/auth"
ELYBY_INJECTOR = "https://authserver.ely.by/api/authlib-injector"


class Worker(QObject):
    progress = Signal(int, str)
    done = Signal(str)
    failed = Signal(str)

    def __init__(self, action: str, username: str = "", login_data: dict | None = None, game_dir: Path | None = None, ram_gb: int = 4):
        super().__init__()
        self.action = action
        self.username = username
        self.login_data = login_data
        self.game_dir = Path(game_dir) if game_dir else Path(os.getenv("APPDATA", str(Path.home()))) / ".xdvisuals"
        self.ram_gb = max(2, min(int(ram_gb), 16))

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
        self.game_dir.mkdir(parents=True, exist_ok=True)
        self.progress.emit(0, "Проверяем и устанавливаем Minecraft…")
        minecraft_launcher_lib.install.install_minecraft_version(
            GAME_VERSION, str(self.game_dir), callback=self.callback()
        )
        self.progress.emit(65, "Устанавливаем Fabric…")
        minecraft_launcher_lib.fabric.install_fabric(
            GAME_VERSION, str(self.game_dir), callback=self.callback()
        )
        self.progress.emit(85, "Загружаем XDvisuals…")
        self.install_mod()
        self.progress.emit(100, "Готово: Minecraft + Fabric + XDvisuals установлены.")
        self.done.emit("Установка завершена. Выбери оффлайн-аккаунт или войди через Ely.by, затем нажми «Играть».")

    def install_mod(self):
        mods_dir = self.game_dir / "mods"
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

    def ensure_authlib_injector(self):
        injector_dir = self.game_dir / "libraries" / "authlib-injector"
        injector_dir.mkdir(parents=True, exist_ok=True)
        target = injector_dir / "authlib-injector.jar"
        if target.exists() and target.stat().st_size > 100_000:
            return target
        self.progress.emit(92, "Загружаем Authlib Injector для Ely.by…")
        metadata_url = "https://authlib-injector.yushi.moe/artifact/latest.json"
        request = urllib.request.Request(metadata_url, headers={"User-Agent": "XDvisuals-Loader"})
        with urllib.request.urlopen(request, timeout=30) as response:
            metadata = json.loads(response.read().decode("utf-8"))
        download_url = metadata.get("download_url") or metadata.get("downloadUrl")
        if not download_url:
            raise RuntimeError("Сервис Authlib Injector не вернул ссылку на загрузку.")
        req = urllib.request.Request(download_url, headers={"User-Agent": "XDvisuals-Loader"})
        with urllib.request.urlopen(req, timeout=60) as response:
            jar = response.read()
        if not jar.startswith(b"PK") or len(jar) < 100_000:
            raise RuntimeError("Не удалось скачать корректный Authlib Injector.")
        target.write_bytes(jar)
        return target

    def launch_game(self):
        if not self.login_data:
            raise RuntimeError("Сначала выберите оффлайн-аккаунт или войдите через Ely.by.")
        self.progress.emit(0, "Проверяем файлы игры…")
        minecraft_launcher_lib.install.install_minecraft_version(GAME_VERSION, str(self.game_dir), callback=self.callback())
        fabric_versions = minecraft_launcher_lib.utils.get_installed_versions(str(self.game_dir))
        target = next((v["id"] for v in fabric_versions if v["id"].startswith("fabric-loader-") and v["id"].endswith("-" + GAME_VERSION)), None)
        if not target:
            minecraft_launcher_lib.fabric.install_fabric(GAME_VERSION, str(self.game_dir), callback=self.callback())
            fabric_versions = minecraft_launcher_lib.utils.get_installed_versions(str(self.game_dir))
            target = next((v["id"] for v in fabric_versions if v["id"].startswith("fabric-loader-") and v["id"].endswith("-" + GAME_VERSION)), None)
        if not target:
            raise RuntimeError("Не удалось найти установленный профиль Fabric.")
        if not (self.game_dir / "mods" / "xdvisuals.jar").exists():
            self.progress.emit(90, "XDvisuals не найден — устанавливаем мод…")
            self.install_mod()
        options = {
            "username": self.login_data["name"],
            "uuid": self.login_data["id"],
            "token": self.login_data.get("access_token", ""),
            "user_type": "legacy",
            "gameDirectory": str(self.game_dir),
        }
        command = minecraft_launcher_lib.command.get_minecraft_command(target, str(self.game_dir), options)
        cp = next((i for i, arg in enumerate(command) if arg in ("-cp", "-classpath", "--class-path")), None)
        if cp is not None:
            command[cp:cp] = ["-Xms1G", f"-Xmx{self.ram_gb}G"]
        if self.login_data["type"] == "elyby":
            injector = self.ensure_authlib_injector()
            agent_arg = "-javaagent:" + str(injector) + "=" + ELYBY_INJECTOR
            classpath_index = next((i for i, arg in enumerate(command) if arg in ("-cp", "-classpath", "--class-path")), None)
            if classpath_index is None:
                raise RuntimeError("Не удалось добавить Ely.by Authlib Injector в параметры Java.")
            command.insert(classpath_index, agent_arg)
        self.progress.emit(100, "Запускаем Minecraft с XDvisuals…")
        subprocess.Popen(command, cwd=str(self.game_dir))
        self.done.emit("Minecraft запущен. XDvisuals загружен из папки mods.")



class AnimatedButton(QPushButton):
    """Button with a restrained animated blue glow on hover."""
    def __init__(self, text="", parent=None):
        super().__init__(text, parent)
        self.shadow = QGraphicsDropShadowEffect(self)
        self.shadow.setBlurRadius(0)
        self.shadow.setOffset(0, 0)
        self.shadow.setColor(QColor(245, 245, 245, 120))
        self.setGraphicsEffect(self.shadow)
        self._glow = QPropertyAnimation(self.shadow, b"blurRadius", self)
        self._glow.setDuration(190)
        self._glow.setEasingCurve(QEasingCurve.Type.OutCubic)

    def _animate_glow(self, target):
        self._glow.stop()
        self._glow.setStartValue(self.shadow.blurRadius())
        self._glow.setEndValue(target)
        self._glow.start()

    def enterEvent(self, event):
        self._animate_glow(17)
        super().enterEvent(event)

    def leaveEvent(self, event):
        self._animate_glow(0)
        super().leaveEvent(event)

class MainWindow(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle(APP_NAME)
        self.setMinimumSize(820, 600)
        self.resize(900, 660)
        self.login_data = None
        self.thread = None
        self.worker = None
        self.settings = QSettings("XDvisuals", "Loader")
        self.game_dir = Path(self.settings.value("game_dir", str(GAME_DIR)))
        self.ram_gb = int(self.settings.value("ram_gb", 4))
        self._intro_animation = None
        self._progress_animation = None
        self._intro_started = False

        root = QWidget()
        layout = QVBoxLayout(root)
        layout.setContentsMargins(34, 28, 34, 28)
        layout.setSpacing(16)

        header = QHBoxLayout()
        logo = QLabel()
        logo.setObjectName("logo")
        logo.setAlignment(Qt.AlignmentFlag.AlignCenter)
        logo_path = Path(getattr(sys, "_MEIPASS", Path(__file__).resolve().parent)) / "logo.png"
        logo_pixmap = QPixmap(str(logo_path))
        if not logo_pixmap.isNull():
            logo.setPixmap(logo_pixmap.scaled(
                56, 56,
                Qt.AspectRatioMode.KeepAspectRatio,
                Qt.TransformationMode.SmoothTransformation
            ))
            self.setWindowIcon(QIcon(str(logo_path)))
        else:
            logo.setText("XD")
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
        self.settings_button = QPushButton("⚙ Настройки")
        self.settings_button.setObjectName("secondary")
        self.settings_button.clicked.connect(self.open_settings)
        header.addWidget(self.settings_button)
        layout.addLayout(header)

        hero = QLabel("XDvisuals  /  ТВОЙ MINECRAFT, ТВОИ ПРАВИЛА")
        hero.setObjectName("hero")
        layout.addWidget(hero)

        card_widget = QWidget()
        card_widget.setObjectName("panel")
        card = QVBoxLayout(card_widget)
        card.setContentsMargins(18, 16, 18, 16)
        card.setSpacing(10)
        card.addWidget(QLabel("ВЕРСИЯ ИГРЫ"))
        self.version = QComboBox()
        self.version.addItem("Minecraft 1.21.4 · Fabric", GAME_VERSION)
        self.version.setEnabled(False)
        card.addWidget(self.version)
        info = QLabel("Отдельная папка игры • Fabric устанавливается автоматически • XDvisuals обновляется из GitHub Releases")
        info.setObjectName("muted")
        info.setWordWrap(True)
        card.addWidget(info)
        layout.addWidget(card_widget)

        self.progress = QProgressBar()
        self.progress.setValue(0)
        layout.addWidget(self.progress)
        self.status = QLabel("Готов к установке.")
        self.status.setObjectName("muted")
        layout.addWidget(self.status)

        actions = QHBoxLayout()
        self.install_button = AnimatedButton("УСТАНОВИТЬ XDvisuals")
        self.install_button.clicked.connect(self.install)
        self.offline_button = AnimatedButton("ОФФЛАЙН")
        self.offline_button.clicked.connect(self.login_offline)
        self.offline_button.setObjectName("secondary")
        self.login_button = AnimatedButton("ВОЙТИ ЧЕРЕЗ ELY.BY")
        self.login_button.clicked.connect(self.login_elyby)
        self.login_button.setObjectName("secondary")
        self.play_button = AnimatedButton("ИГРАТЬ")
        self.play_button.clicked.connect(self.play)
        self.play_button.setEnabled(False)
        actions.addWidget(self.install_button)
        actions.addWidget(self.offline_button)
        actions.addWidget(self.login_button)
        actions.addWidget(self.play_button)
        layout.addLayout(actions)

        self.log = QTextEdit()
        self.log.setReadOnly(True)
        self.log.setObjectName("log")
        self.log.setPlaceholderText("Здесь будут отображаться установка, обновления и ошибки.")
        layout.addWidget(self.log, 1)
        self.setCentralWidget(root)
        self.setStyleSheet("""
            QMainWindow, QWidget { background: #0b0b0b; color: #f2f2f2; font-family: Segoe UI; font-size: 13px; }
            QLabel#logo { background: #050505; color: #ffffff; border: 1px solid #444444; border-radius: 14px; min-width: 62px; max-width: 62px; min-height: 62px; max-height: 62px; }
            QLabel#title { font-size: 27px; font-weight: 900; letter-spacing: 1px; color: #ffffff; }
            QLabel#hero { background: #171717; color: #ffffff; border: 1px solid #3a3a3a; border-radius: 14px; padding: 18px 20px; font-size: 16px; font-weight: 900; letter-spacing: 1px; }
            QWidget#panel { background: #141414; border: 1px solid #333333; border-radius: 14px; }
            QLabel#muted { color: #a0a0a0; }
            QPushButton { background: #f2f2f2; color: #080808; border: 0; border-radius: 10px; padding: 13px 16px; font-weight: 850; }
            QPushButton:hover { background: #ffffff; color: #000000; }
            QPushButton:disabled { background: #333333; color: #777777; }
            QPushButton#secondary { background: #242424; color: #f2f2f2; border: 1px solid #484848; }
            QPushButton#secondary:hover { background: #333333; border-color: #777777; }
            QComboBox, QLineEdit, QTextEdit { background: #101010; color: #f2f2f2; border: 1px solid #3b3b3b; border-radius: 8px; padding: 10px; }
            QTextEdit#log { background: #090909; border: 1px solid #303030; border-radius: 12px; padding: 12px; }
            QProgressBar { background: #292929; border: 0; border-radius: 6px; height: 12px; text-align: center; color: #ffffff; }
            QProgressBar::chunk { background: #eeeeee; border-radius: 6px; }
        """)

    def showEvent(self, event):
        super().showEvent(event)
        if not self._intro_started:
            self._intro_started = True
            self.setWindowOpacity(0.0)
            self._intro_animation = QPropertyAnimation(self, b"windowOpacity", self)
            self._intro_animation.setDuration(520)
            self._intro_animation.setEasingCurve(QEasingCurve.Type.OutCubic)
            self._intro_animation.setStartValue(0.0)
            self._intro_animation.setEndValue(1.0)
            self._intro_animation.start()

    def open_settings(self):
        dialog = QDialog(self)
        dialog.setWindowTitle("Настройки XDvisuals")
        dialog.setMinimumWidth(460)
        form = QFormLayout(dialog)
        folder = QLineEdit(str(self.game_dir))
        browse = QPushButton("Обзор…")
        browse.setObjectName("secondary")
        def pick_folder():
            selected = QFileDialog.getExistingDirectory(dialog, "Папка Minecraft", folder.text())
            if selected:
                folder.setText(selected)
        browse.clicked.connect(pick_folder)
        row = QHBoxLayout()
        row.addWidget(folder, 1)
        row.addWidget(browse)
        wrapper = QWidget()
        wrapper.setLayout(row)
        form.addRow("Папка игры:", wrapper)
        memory = QComboBox()
        for amount in (2, 3, 4, 5, 6, 8, 10, 12, 16):
            memory.addItem(str(amount) + " ГБ", amount)
        idx = memory.findData(self.ram_gb)
        memory.setCurrentIndex(idx if idx >= 0 else memory.findData(4))
        form.addRow("Оперативная память:", memory)
        buttons = QDialogButtonBox(QDialogButtonBox.StandardButton.Save | QDialogButtonBox.StandardButton.Cancel)
        buttons.button(QDialogButtonBox.StandardButton.Save).setText("Сохранить")
        buttons.accepted.connect(dialog.accept)
        buttons.rejected.connect(dialog.reject)
        form.addRow(buttons)
        if dialog.exec() == QDialog.DialogCode.Accepted:
            path = folder.text().strip()
            if not path:
                QMessageBox.warning(self, "Настройки", "Укажи папку игры.")
                return
            self.game_dir = Path(path).expanduser()
            self.ram_gb = int(memory.currentData())
            self.settings.setValue("game_dir", str(self.game_dir))
            self.settings.setValue("ram_gb", self.ram_gb)
            self.log.append("Настройки сохранены. RAM: " + str(self.ram_gb) + " ГБ.")
            self.status.setText("Настройки сохранены.")
    def start_worker(self, action):
        self.set_busy(True)
        self.thread = QThread()
        self.worker = Worker(action, login_data=self.login_data, game_dir=self.game_dir, ram_gb=self.ram_gb)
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
        self.offline_button.setEnabled(not busy)
        self.settings_button.setEnabled(not busy)

    def on_progress(self, value, message):
        if value >= 0:
            if self._progress_animation is not None:
                self._progress_animation.stop()
            self._progress_animation = QPropertyAnimation(self.progress, b"value", self)
            self._progress_animation.setDuration(260)
            self._progress_animation.setEasingCurve(QEasingCurve.Type.OutCubic)
            self._progress_animation.setStartValue(self.progress.value())
            self._progress_animation.setEndValue(value)
            self._progress_animation.start()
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

    def login_offline(self):
        nickname, accepted = QInputDialog.getText(
            self, "Оффлайн-аккаунт", "Введи игровой ник (3–16 символов):"
        )
        if not accepted:
            return
        nickname = nickname.strip()
        import re
        if not re.fullmatch(r"[A-Za-z0-9_]{3,16}", nickname):
            QMessageBox.warning(self, "Неверный ник", "Ник должен содержать 3–16 символов: латинские буквы, цифры или _.")
            return
        raw = bytearray(hashlib.md5(("OfflinePlayer:" + nickname).encode("utf-8")).digest())
        raw[6] = (raw[6] & 0x0F) | 0x30
        raw[8] = (raw[8] & 0x3F) | 0x80
        offline_uuid = str(uuid_lib.UUID(bytes=bytes(raw)))
        self.login_data = {"type": "offline", "name": nickname, "id": offline_uuid, "access_token": ""}
        self.account_label.setText("Оффлайн: " + nickname)
        self.status.setText("Оффлайн-аккаунт выбран.")
        self.log.append("Выбран оффлайн-аккаунт: " + nickname)
        self.play_button.setEnabled(True)

    def login_elyby(self):
        dialog = QDialog(self)
        dialog.setWindowTitle("Вход через Ely.by")
        dialog.setMinimumWidth(420)
        form = QFormLayout(dialog)
        username = QLineEdit()
        username.setPlaceholderText("E-mail или логин Ely.by")
        password = QLineEdit()
        password.setEchoMode(QLineEdit.EchoMode.Password)
        password.setPlaceholderText("Пароль")
        twofa = QLineEdit()
        twofa.setPlaceholderText("Код 2FA (если включён)")
        form.addRow("Логин:", username)
        form.addRow("Пароль:", password)
        form.addRow("2FA:", twofa)
        buttons = QDialogButtonBox(QDialogButtonBox.StandardButton.Ok | QDialogButtonBox.StandardButton.Cancel)
        buttons.button(QDialogButtonBox.StandardButton.Ok).setText("Войти")
        buttons.button(QDialogButtonBox.StandardButton.Cancel).setText("Отмена")
        buttons.accepted.connect(dialog.accept)
        buttons.rejected.connect(dialog.reject)
        form.addRow(buttons)
        if dialog.exec() != QDialog.DialogCode.Accepted:
            return
        login = username.text().strip()
        secret = password.text()
        code = twofa.text().strip()
        if not login or not secret:
            QMessageBox.warning(self, "Ely.by", "Введи логин и пароль.")
            return
        payload = {
            "agent": {"name": "Minecraft", "version": 1},
            "username": login,
            "password": secret + (":" + code if code else ""),
            "requestUser": True
        }
        try:
            request = urllib.request.Request(
                ELYBY_API + "/authenticate",
                data=json.dumps(payload).encode("utf-8"),
                headers={"Content-Type": "application/json", "User-Agent": "XDvisuals-Loader"}
            )
            with urllib.request.urlopen(request, timeout=30) as response:
                auth = json.loads(response.read().decode("utf-8"))
            profile = auth.get("selectedProfile")
            if not profile:
                profiles = auth.get("availableProfiles", [])
                profile = profiles[0] if profiles else None
            if not profile or not auth.get("accessToken"):
                raise RuntimeError("Ely.by не вернул игровой профиль. Проверь привязку Minecraft Java.")
            self.login_data = {
                "type": "elyby",
                "name": profile["name"],
                "id": profile["id"],
                "access_token": auth["accessToken"],
                "client_token": auth.get("clientToken", "")
            }
            self.account_label.setText("Ely.by: " + profile["name"])
            self.status.setText("Вход через Ely.by выполнен.")
            self.log.append("Успешный вход через Ely.by: " + profile["name"])
            self.play_button.setEnabled(True)
        except urllib.error.HTTPError as exc:
            detail = exc.read().decode("utf-8", errors="replace")
            QMessageBox.critical(self, "Ошибка Ely.by", "Сервер отклонил вход (" + str(exc.code) + "). Проверь логин, пароль и 2FA.\n" + detail[:500])
        except Exception as exc:
            QMessageBox.critical(self, "Ошибка Ely.by", type(exc).__name__ + ": " + str(exc))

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
