#!/usr/bin/env python3
"""Bildirim sesleri: 9 kısa, yumuşak ses SIFIRDAN SENTEZLENİR (numpy). Hiçbir kayıt veya örnek
kullanılmaz; bu yüzden telif sorunu yoktur (CC0 / kamu malı sayılabilir).
  bildirim_1 "Zil"          : tek yumuşak zil vuruşu (A5), uzun sönümlü
  bildirim_2 "Üç nota"      : yukarı doğru üç notalık kısa melodi (C5-E5-G5)
  bildirim_3 "Damla"        : iki sulu damla sesi (E5, B4), kısa
  bildirim_4 "Kuş cıvıltısı": kısa kuş ötüşü (inen cıvıltılar, titrek bir tril ve yükselen ıslık)
  bildirim_5 "Rüzgâr çanı"  : pentatonik, rastgele aralıklarla çalan ince metal çubuklar
  bildirim_6 "Arp"          : yumuşak, yukarı doğru arp çırpışı (D dur)
  bildirim_7 "Kristal"      : cam bardağa dokunur gibi iki parlak ton
  bildirim_8 "Guguk kuşu"   : guguk kuşunun iki notalık ("guk-kuu") ötüşü, iki kez
  bildirim_9 "Bülbül"       : giderek güçlenen uzun ıslıklar, hızlı şakıma ve bitiş süsü
Tesbih boncuğu sesi: tesbih_1 (iki boncuğun değmesi; yaklaşık 30 ms).
Çıktı: Ogg Vorbis (Android'in bildirim sesleri için önerdiği biçim), mono 44,1 kHz.
Bütün seslerin algılanan yüksekliği aynı seviyeye (RMS) getirilir.
Kullanım: python3 tools/bildirim_sesleri_uret.py   (ffmpeg + libvorbis gerekir) -> app/src/main/res/raw/bildirim_N.ogg
"""
import os
import subprocess
import wave

import numpy as np

SR = 44100
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "raw")
rng = np.random.default_rng(7)  # rüzgâr çanı her üretimde aynı çıksın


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


def chirp(f0, f1, dur, level=1.0, vib=0.0, vib_hz=0.0, curve=1.0):
    """Kuş cıvıltısı: f0'dan f1'e kayan ıslık; yumuşak açılıp kapanan, hafif titrek."""
    n = int(SR * dur)
    x = np.linspace(0, 1, n)
    f = f0 + (f1 - f0) * x ** curve
    if vib:
        f = f * (1 + vib * np.sin(2 * np.pi * vib_hz * np.arange(n) / SR))
    phase = 2 * np.pi * np.cumsum(f) / SR
    a = np.sin(np.pi * x) ** 1.5
    s = np.sin(phase) + 0.12 * np.sin(2 * phase)  # az miktarda üst ses: daha doğal
    return level * a * s / np.max(np.abs(s))


def chime(freq, dur, level=1.0):
    """Rüzgâr çanı: ince metal çubuk (uyumsuz üst sesler, uzun sönüm)."""
    n = int(SR * dur)
    t = np.arange(n) / SR
    s = np.zeros(n)
    for mult, amp, dec in [(1.0, 1.0, 1.1), (2.756, 0.5, 0.45), (5.404, 0.25, 0.2)]:
        s += amp * np.sin(2 * np.pi * freq * mult * t) * np.exp(-t / dec)
    s *= np.minimum(1.0, t / 0.002)
    return level * s / np.max(np.abs(s))


def pluck(freq, dur, level=1.0):
    """Arp teli: Karplus-Strong telli çalgı sentezi."""
    n = int(SR * dur)
    period = int(SR / freq)
    buf = rng.uniform(-1, 1, period)
    out = np.zeros(n)
    for i in range(n):
        out[i] = buf[i % period]
        buf[i % period] = 0.996 * 0.5 * (buf[i % period] + buf[(i + 1) % period])
    out *= np.minimum(1.0, np.arange(n) / (SR * 0.002))
    return level * out / np.max(np.abs(out))


def glass(freq, dur, level=1.0):
    """Kristal: cam bardağa dokunuş (saf ton + çok hafif ikinci ton, çok uzun sönüm)."""
    n = int(SR * dur)
    t = np.arange(n) / SR
    s = np.sin(2 * np.pi * freq * t) + 0.18 * np.sin(2 * np.pi * freq * 2.32 * t) * np.exp(-t / 0.15)
    s *= np.exp(-t / 0.7) * np.minimum(1.0, t / 0.003)
    return level * s / np.max(np.abs(s))


def guguk(freq, dur, level=1.0):
    """Guguk kuşu notası: flüte benzer yumuşak, hafif nefesli ton; başta azıcık yükselip oturur."""
    n = int(SR * dur)
    t = np.arange(n) / SR
    f = freq * (1 - 0.05 * np.exp(-t / 0.025) - 0.02 * t / dur)
    ph = 2 * np.pi * np.cumsum(f) / SR
    s = np.sin(ph) + 0.16 * np.sin(2 * ph) + 0.07 * np.sin(3 * ph)
    s *= np.minimum(1.0, t / 0.03) * np.minimum(1.0, (dur - t) / 0.09)
    return level * s / np.max(np.abs(s))


def boncuk():
    """Boncuk sesi: kullanıcının örnek videosundaki "tık"ın ölçülerine (tonlar, sönmeler, art arda üç
    küçük değme) göre sentezlenir; videodan ses kopyalanmaz."""
    ton = [2724, 4076, 5023, 6063, 1598]        # Hz
    sonme = [4.14, 0.86, 0.92, 3.31, 1.44]  # ms
    faz = [0.17, 6.28, 2.94, 1.82, 0.96]
    vurus = [  # (an ms, tonların genlikleri)
        (1.44, [0.121, 0.572, 0.404, -0.148, 0.029]),
        (4.51, [-0.044, 1.410, 1.390, 0.031, 0.048]),
        (9.81, [-0.052, 0.349, -0.337, 0.004, -0.012]),
    ]
    n = int(SR * 0.09)
    t = np.arange(n) / SR * 1000
    s = np.zeros(n)
    for at, genlik in vurus:
        u = t - at
        acilis = 1 / (1 + np.exp(-np.clip(u / 0.887, -50, 50)))
        for f, d, p, a in zip(ton, sonme, faz, genlik):
            s += a * acilis * np.exp(-np.maximum(u, 0) / d) * np.sin(2 * np.pi * f * u / 1000 + p)
    return s / np.max(np.abs(s))


def place(track, sig, at):
    i = int(SR * at)
    track[i:i + len(sig)] += sig[:len(track) - i]


HEDEF_RMS = 10 ** (-17.0 / 20)  # bütün sesler aynı yükseklikte duyulsun


def save(name, x, sessiz_son=0.03, tepe_hedef=None):
    rms = np.sqrt(np.mean(x[np.abs(x) > 1e-4] ** 2))
    x = x * (HEDEF_RMS / rms)
    tepe = np.max(np.abs(x))
    if tepe > 0.89:  # kırpılma olmasın
        x = x * (0.89 / tepe)
    if tepe_hedef:  # çok kısa sesler tepeye göre ayarlanır
        x = x * (tepe_hedef / np.max(np.abs(x)))
    n = int(SR * sessiz_son)
    x[-n:] *= np.linspace(1, 0, n)  # tık sesi olmasın diye son 30 ms kısılır
    wav = os.path.join(OUT, name + ".wav")
    with wave.open(wav, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes((x * 32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", wav, "-ac", "1",
                    "-c:a", "libvorbis", "-q:a", "5", os.path.join(OUT, name + ".ogg")], check=True)
    os.remove(wav)


# 1 Zil
t = np.zeros(int(SR * 2.6)); place(t, bell(880.0, 2.6, 0.9), 0.0); save("bildirim_1", t)
# 2 Üç nota
t = np.zeros(int(SR * 2.0))
for i, f in enumerate([523.25, 659.25, 783.99]):
    place(t, mallet(f, 1.1, 0.45, 1.0 if i == 2 else 0.85), 0.28 * i)
save("bildirim_2", t)
# 3 Damla
t = np.zeros(int(SR * 1.0)); place(t, drop(659.25, 0.5), 0.0); place(t, drop(493.88, 0.5, 0.85), 0.38); save("bildirim_3", t)
# 4 Kuş cıvıltısı: üç inen cıvıltı, kısa bir tril, sonunda yükselen "tüü-i" ıslığı
t = np.zeros(int(SR * 1.7))
at = 0.02
for i, (a, b) in enumerate([(5200, 3600), (5000, 3400), (4800, 3200)]):
    place(t, chirp(a, b, 0.085, 0.9, curve=0.6), at); at += 0.13
at += 0.12
for i in range(7):
    place(t, chirp(3300, 4300, 0.035, 0.75, curve=1.0), at); at += 0.05
at += 0.12
place(t, chirp(2600, 4100, 0.30, 1.0, vib=0.02, vib_hz=28, curve=2.0), at)
at += 0.42
place(t, chirp(4400, 3000, 0.09, 0.8, curve=0.6), at)
save("bildirim_4", t)
# 5 Rüzgâr çanı (pentatonik A: A6 B6 C#7 E7 F#7)
t = np.zeros(int(SR * 2.8))
notalar = [1760.0, 1975.5, 2217.5, 2637.0, 2960.0]
at = 0.0
for k in range(7):
    place(t, chime(notalar[rng.integers(0, len(notalar))], 1.9, rng.uniform(0.55, 1.0)), at)
    at += rng.uniform(0.09, 0.2)
save("bildirim_5", t)
# 6 Arp (D dur yukarı: D4 F#4 A4 D5 F#5)
t = np.zeros(int(SR * 2.4))
for i, f in enumerate([293.66, 369.99, 440.0, 587.33, 739.99]):
    place(t, pluck(f, 1.7, 0.75 + 0.05 * i), 0.075 * i)
save("bildirim_6", t)
# 7 Kristal (E6 ve B6)
t = np.zeros(int(SR * 2.3)); place(t, glass(1318.5, 2.0), 0.0); place(t, glass(1975.5, 1.9, 0.8), 0.32); save("bildirim_7", t)

# 8 Guguk kuşu (küçük üçlü aşağı: "guk-kuu", iki kez)
t = np.zeros(int(SR * 2.1))
for at in (0.02, 1.08):
    place(t, guguk(698.5, 0.20), at); place(t, guguk(587.3, 0.36, 0.95), at + 0.33)
save("bildirim_8", t)
# 9 Bülbül: güçlenen dört ıslık, hızlı şakıma (iki perdeli), yükselen bitiş
t = np.zeros(int(SR * 2.75))
at = 0.02
for i in range(4):
    place(t, chirp(2450, 2150, 0.20, 0.35 + 0.2 * i, vib=0.004, vib_hz=18), at); at += 0.25
at += 0.05
for i in range(9):
    place(t, chirp(3500, 1900, 0.05, 0.95, curve=0.5), at); at += 0.075
at += 0.08
for i in range(6):
    place(t, chirp(2900, 4600, 0.032, 0.7), at); at += 0.045
at += 0.05
place(t, chirp(2300, 3900, 0.24, 0.9, vib=0.015, vib_hz=24, curve=1.6), at)
save("bildirim_9", t)

# Tesbih boncuğu
save("tesbih_1", boncuk(), sessiz_son=0.02, tepe_hedef=0.85)

for i in range(1, 10):
    p = os.path.join(OUT, "bildirim_%d.ogg" % i)
    print(p, os.path.getsize(p) // 1024, "KB")
