"""IdlePay SDK for Python apps.

With the user's consent, it shares this device's own internet connection, and
the app's IdlePay account earns for every full hour the device is online. It
loads the IdlePay C library shipped next to this file (idlepay.dll,
libidlepay.so or libidlepay.dylib) or the one IDLEPAY_LIB names.

    import idlepay
    idlepay.start(key="ipsk_...", data_dir="/a/folder/the/app/owns", consent=True)
    print(idlepay.status())
    idlepay.stop()
"""

import ctypes
import json
import os
import sys

__all__ = ["start", "stop", "set_paused", "reconnect", "status"]


def _load():
    path = os.environ.get("IDLEPAY_LIB")
    if not path:
        name = {"win32": "idlepay.dll", "darwin": "libidlepay.dylib"}.get(sys.platform, "libidlepay.so")
        path = os.path.join(os.path.dirname(os.path.abspath(__file__)), name)
    lib = ctypes.CDLL(path)
    lib.IdlePayStart.argtypes = [ctypes.c_char_p]
    lib.IdlePayStart.restype = ctypes.c_void_p
    lib.IdlePayStatus.restype = ctypes.c_void_p
    lib.IdlePaySetPaused.argtypes = [ctypes.c_int]
    lib.IdlePayFree.argtypes = [ctypes.c_void_p]
    return lib


_lib = _load()


def _take(ptr):
    """Copies and frees a string the library returned."""
    if not ptr:
        return None
    try:
        return ctypes.string_at(ptr).decode("utf-8")
    finally:
        _lib.IdlePayFree(ptr)


def start(key, data_dir, consent, device_id="", name="", max_daily_mb=0, api_url=""):
    """Starts sharing in the background; raises RuntimeError if it can't.

    key: the app's SDK key (ipsk_...) from the IdlePay dashboard.
    data_dir: a private folder the SDK keeps its token and state in.
    consent: True once the user agreed to share their connection.
    device_id: a stable id of this install ("" for the OS machine id).
    max_daily_mb: stop sharing for the rest of the UTC day after this much.
    """
    options = {"key": key, "data_dir": data_dir, "consent": bool(consent), "device_id": device_id,
               "name": name, "max_daily_mb": int(max_daily_mb), "api_url": api_url}
    err = _take(_lib.IdlePayStart(json.dumps(options).encode("utf-8")))
    if err:
        raise RuntimeError(err)


def stop():
    """Stops sharing."""
    _lib.IdlePayStop()


def set_paused(paused):
    """Pauses (on a metered network, on battery, ...) or resumes sharing."""
    _lib.IdlePaySetPaused(1 if paused else 0)


def reconnect():
    """Connects again at once; call it when the network changed."""
    _lib.IdlePayReconnect()


def status():
    """Returns {"running", "state", "message", "public_ip", "device_id"}."""
    return json.loads(_take(_lib.IdlePayStatus()))
