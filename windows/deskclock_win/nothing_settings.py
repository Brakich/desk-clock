"""Настройки часов: хранение и рассылка на телефон."""

from __future__ import annotations

import json
import logging
from pathlib import Path
from typing import Any, Callable

log = logging.getLogger("deskclock.settings")

DEFAULTS: dict[str, Any] = {
    "theme": "nothing", "accent": "#E8232A", "radius": 20, "density": 100,
    "clock": 58, "bright": 100, "h24": True, "blink": True, "secs": True,
    "hints": True, "dt": 300, "hold": 1200, "swipe": 90,
    "shutdown": True, "needPw": True, "notif": True, "dnd": False,
    "max": 12, "media": True, "gifFit": "contain", "gifZoom": 100,
    "gifRadius": 16, "gifAuto": True,
}


class NothingSettings:
    def __init__(self, folder: Path, on_change: Callable[[dict], None] | None = None) -> None:
        self.path = folder / "nothing.json"
        self.on_change = on_change
        self.values: dict[str, Any] = dict(DEFAULTS)
        self.load()

    def load(self) -> None:
        if not self.path.exists():
            return
        try:
            stored = json.loads(self.path.read_text(encoding="utf-8"))
            if isinstance(stored, dict):
                for key in DEFAULTS:
                    if key in stored:
                        self.values[key] = stored[key]
        except (OSError, ValueError) as error:
            log.warning("nothing.json не прочитан: %s", error)

    def save(self) -> None:
        self.path.parent.mkdir(parents=True, exist_ok=True)
        self.path.write_text(json.dumps(self.values, ensure_ascii=False, indent=2), encoding="utf-8")

    def frame(self) -> str:
        payload = dict(self.values)
        payload["t"] = "settings"
        return json.dumps(payload, ensure_ascii=False)

    def update(self, patch: dict[str, Any]) -> dict[str, Any]:
        changed = False
        for key, value in patch.items():
            if key in DEFAULTS and self.values.get(key) != value:
                self.values[key] = value
                changed = True
        if changed:
            self.save()
            if self.on_change is not None:
                self.on_change(self.values)
        return self.values

    def reset(self) -> dict[str, Any]:
        self.values = dict(DEFAULTS)
        self.save()
        if self.on_change is not None:
            self.on_change(self.values)
        return self.values