#!/usr/bin/env python3
"""Bildirim sesleri: 3 kısa, yumuşak ses SIFIRDAN SENTEZLENİR (numpy). Hiçbir kayıt veya örnek
kullanılmaz; bu yüzden telif sorunu yoktur (CC0 / kamu malı sayılabilir).
  bildirim_1 "Zil"     : tek yumuşak zil vuruşu (A5), uzun sönümlü
  bildirim_2 "Üç nota" : yukarı doğru üç notalık kısa melodi (C5-E5-G5)
  bildirim_3 "Damla"   : iki sulu damla sesi (E5, B4), kısa
Kullanım: python3 tools/bildirim_sesleri_uret.py   (ffmpeg gerekir) -> app/src/main/res/raw/bildirim_N.mp3
"""
import os
import subprocess
import wave

import numpy as np

SR = 44100
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "raw")


def env(n, attack, decay):
    t = np.arange(n) / SR
    return np.minimum(1.0, t / attack) * np.exp(-t / decay)


def bell(freq, dur, decay, level=1.0):
    n = int(SR * dur)
    t = np.arange(n) / SR
    s = np.zeros(n)
    # Zil: temel + hafif uyumsuz üst sesler, üst sesler daha hızlı söner
    for mult, amp, dec in [(1.0, 1.0, 1.0), (2.01, 0.45, 0.6), (2.76, 0.25, 0.4), (4.07, 0.12, 0.25), (5.4, 0.06, 0.18)]:
        s += amp * np.sin(2 * np.pi * freq * mult * t) * np.exp(-t / (decay * dec))
    s *= np.minimum(1.0, t / 0.004)
    return level * s / np.max(np.abs(s))


def mallet(freq, dur, decay, level=1.0):
    n = int(SR * dur)
    t = np.arange(n) / SR
    s = np.sin(2 * np.pi * freq * t) + 0.3 * np.sin(2 * np.pi * freq * 2 * t) * np.exp(-t / 0.08)
    s *= env(n, 0.006, decay)
    return level * s / np.max(np.abs(s))


def drop(freq, dur, level=1.0):
    n = int(SR * dur)
    t = np.arange(n) / SR
    f = freq * (1.0 + 0.55 * np.exp(-t / 0.04))  # yukarıdan aşağı kayan kısa "pıt"
    phase = 2 * np.pi * np.cumsum(f) / SR
    s = np.sin(phase) * np.exp(-t / 0.11) * np.minimum(1.0, t / 0.003)
    return level * s / np.max(np.abs(s))


def place(track, sig, at):
    i = int(SR * at)
    track[i:i + len(sig)] += sig[:len(track) - i]


def save(name, x):
    x = x / np.max(np.abs(x)) * 0.8
    n = int(SR * 0.03)
    x[-n:] *= np.linspace(1, 0, n)  # tık sesi olmasın diye son 30 ms kısılır
    wav = os.path.join(OUT, name + ".wav")
    with wave.open(wav, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((x * 32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", wav, "-ac", "1", "-b:a", "96k",
                    os.path.join(OUT, name + ".mp3")], check=True)
    os.remove(wav)


t1 = np.zeros(int(SR * 2.6)); place(t1, bell(880.0, 2.6, 0.9), 0.0); save("bildirim_1", t1)
t2 = np.zeros(int(SR * 2.0))
for i, f in enumerate([523.25, 659.25, 783.99]):
    place(t2, mallet(f, 1.1, 0.45, 1.0 if i == 2 else 0.85), 0.28 * i)
save("bildirim_2", t2)
t3 = np.zeros(int(SR * 1.0)); place(t3, drop(659.25, 0.5), 0.0); place(t3, drop(493.88, 0.5, 0.85), 0.38); save("bildirim_3", t3)
for i in (1, 2, 3):
    p = os.path.join(OUT, "bildirim_%d.mp3" % i)
    print(p, os.path.getsize(p) // 1024, "KB")
