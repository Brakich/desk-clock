"""Окно настроек. Открывается из меню трея, живёт в отдельном потоке."""

from __future__ import annotations

import logging
import threading
from pathlib import Path

log = logging.getLogger("deskclock.ui")

UI_FILE = Path(__file__).with_name("ui") / "index.html"


class SettingsApi:
    def __init__(self, settings) -> None:
        self._settings = settings

    def get_settings(self) -> dict:
        return self._settings.values

    def set_setting(self, key: str, value) -> dict:
        return self._settings.update({key: value})

    def reset(self) -> dict:
        return self._settings.reset()


def open_settings_window(settings) -> None:
    def run() -> None:
        try:
            import webview
        except ImportError:
            log.error("pywebview не установлен: pip install pywebview")
            return
        if not UI_FILE.exists():
            log.error("нет файла интерфейса: %s", UI_FILE)
            return
        webview.create_window(
            "DeskClock — настройки часов",
            url=str(UI_FILE),
            js_api=SettingsApi(settings),
            width=1000, height=740, min_size=(860, 600),
            background_color="#0B0B0B",
        )
        webview.start()

    threading.Thread(target=run, name="deskclock-settings", daemon=True).start()