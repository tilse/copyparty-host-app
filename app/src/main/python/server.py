import sys
import threading
import inspect
import ctypes
import signal
import os
from copyparty.__main__ import main
from copyparty.__version__ import __version__

thread1=None

_sig = signal.signal
def _trysig(sig, handler):
    try:
        return _sig(sig, handler)
    except Exception as e:
        print(e)
signal.signal = _trysig

def _async_raise(tid, exctype):
    print(f"stopping thread with id {tid} and exctype {exctype}")
    tid = ctypes.c_long(tid)
    if not inspect.isclass(exctype):
        exctype = type(exctype)
    res = ctypes.pythonapi.PyThreadState_SetAsyncExc(tid, ctypes.py_object(exctype))
    print(res)
    if res == 0:
        raise ValueError("invalid thread id")
    elif res != 1:
        ctypes.pythonapi.PyThreadState_SetAsyncExc(tid, None)
        raise SystemError("PyThreadState_SetAsyncExc failed")

def stop_thread(thread):
    _async_raise(thread.ident, SystemExit)

def thread1_run(path):
    if path.endswith(".conf"):
        sys.argv = [
            "copyparty",
            "-c", path,
        ]
    else:
        sys.argv = [
            "copyparty",
            "-v", f"{path}:/:rwmd.",
        ]
    main()
def set_dir(path):
    print(path)
    os.chdir(path)
def start(path):
    print(path)

    global thread1
    if thread1 is not None:
        try:
            stop()
        except Exception:
            pass
    thread1 = threading.Thread(target=thread1_run, args=(path,))
    thread1.start()

def stop():
    print("stop initiated")
    try:
        stop_thread(thread1)
    except Exception as e:
        print("can't stop the server. please restart the app")
        print(e)
    raise SystemError("This is not working, restarting app as fallback")

def ver():
    return __version__
