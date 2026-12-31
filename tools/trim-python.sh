#!/bin/bash
# Makes the smaller Python package of the downloader:
#   trim-python.sh <libpython.zip.so from youtubedl-android's library.aar, arm64-v8a> <output>
# Everything that yt-dlp cannot reach is left out: the terminal, database-manager and test modules with their
# libraries, documentation tools, and a static QuickJS library (the qjs program itself ships separately).
set -e
work=$(mktemp -d); trap 'rm -rf "$work"' EXIT
unzip -q "$1" -d "$work"
cd "$work/usr/lib"
rm -rf quickjs engines-3 ossl-modules/*legacy* \
  lib{curses,ncurses,ncursesw,form,formw,menu,menuw,panel,panelw,tic,tinfo,termcap,readline,history,gdbm,gdbm_compat}.so*
cd python3.12
rm -rf lib2to3 curses dbm pydoc.py pydoc_data doctest.py turtle.py idlelib tkinter ensurepip venv test wsgiref \
  pdb.py bdb.py profile.py pstats.py cProfile.py trace.py tabnanny.py rlcompleter.py antigravity.py this.py \
  __phello__ __hello__.py tempfile.py.orig aifc.py sunau.py sndhdr.py chunk.py nntplib.py telnetlib.py mailbox.py \
  cgi.py cgitb.py pipes.py zipapp.py modulefinder.py pyclbr.py
cd lib-dynload
rm -f _test*.so _xxtest*.so xx*.so _ctypes_test*.so _curses*.so readline*.so _gdbm*.so _dbm*.so _lsprof*.so ossaudiodev*.so audioop*.so
cd "$work"
rm -f "$2"
find usr | LC_ALL=C sort | TZ=UTC zip -q -9 -X -y "$2" -@
