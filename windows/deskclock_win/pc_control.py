"""Команды управления компьютером от часов.

lock     — Win+L через LockWorkStation
unlock   — эмуляция ввода сохранённого пароля
shutdown — полное завершение работы, не сон

Модуль намеренно не трогает protocol.py: существующие типы сообщений
и их тесты остаются нетронутыми.
"""

from __future__ import annotations

import json
import logging
import os
import subprocess
import threading
import time

log = logging.getLogger("deskclock.pc")

SHUTDOWN_DELAY = 0      # секунд до выключения; >0 даёт окно для shutdown /a
UNLOCK_SETTLE = 0.8     # пауза перед вводом пароля на экране блокировки


def lock_workstation() -> None:
    """Эквивалент Win+L."""
    if os.name != "nt":
        log.warning("lock: не Windows, команда пропущена")
        return
    import ctypes
    ctypes.windll.user32.LockWorkStation()
    log.info("ПК заблокирован по команде часов")


def unlock(password: str) -> None:
    """Ввод сохранённого пароля на экране блокировки."""
    if not password:
        log.warning("unlock: пароль пустой")
        return

    def worker() -> None:
        try:
            import pyautogui
        except ImportError:
            log.error("unlock: pyautogui не установлен")
            return
        time.sleep(UNLOCK_SETTLE)
        pyautogui.write(password, interval=0.02)
        pyautogui.press("enter")
        log.info("ПК разблокирован: пароль отправлен")

    threading.Thread(target=worker, name="deskclock-unlock", daemon=True).start()


def shutdown() -> None:
    """Полное завершение работы."""
    if os.name != "nt":
        log.warning("shutdown: не Windows, команда пропущена")
        return
    subprocess.Popen(["shutdown", "/s", "/t", str(SHUTDOWN_DELAY)])
    log.info("Завершение работы через %s с", SHUTDOWN_DELAY)


def cancel_shutdown() -> None:
    """Отмена запланированного выключения."""
    if os.name == "nt":
        subprocess.Popen(["shutdown", "/a"])
        log.info("Выключение отменено")


def dispatch(raw: str, device: str | None = None) -> bool:
    """True — сообщение обработано здесь, дальше по серверу не идёт."""
    if not isinstance(raw, str) or '"t"' not in raw:
        return False
    try:
        msg = json.loads(raw)
    except (ValueError, TypeError):
        return False
    if not isinstance(msg, dict):
        return False

    kind = msg.get("t")
    if kind == "lock":
        lock_workstation()
        return True
    if kind == "unlock":
        unlock(str(msg.get("password") or ""))
        return True
    if kind == "shutdown":
        log.info("Команда выключения от %s", device or "часы")
        shutdown()
        return True
    if kind == "shutdownCancel":
        cancel_shutdown()
        return True
    return False