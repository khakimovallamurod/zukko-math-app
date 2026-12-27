#!/usr/bin/env python3
"""Ilova ovozlari va fon musiqasini noldan sintez qiladi (tashqi namunalar yo'q, litsenziya muammosi yo'q).

Ishlatish: python3 tools/audio/make_sounds.py androidApp/src/main/res/raw
Natija OGG Vorbis (ffmpeg + libvorbis kerak). Bir xil kirish — bir xil natija (tasodifiy son urug'i qat'iy).
"""
import pathlib
import subprocess
import sys
import tempfile
import wave

import numpy as np

RATE = 44100
rng = np.random.default_rng(7)


def freq(note: str) -> float:
    names = {"C": 0, "C#": 1, "D": 2, "D#": 3, "E": 4, "F": 5, "F#": 6, "G": 7, "G#": 8, "A": 9, "A#": 10, "B": 11}
    name, octave = note[:-1], int(note[-1])
    return 440.0 * 2 ** ((names[name] + 12 * (octave + 1) - 69) / 12)


def t_axis(seconds: float) -> np.ndarray:
    return np.arange(int(seconds * RATE)) / RATE


def bell(f: float, seconds: float, decay: float = 6.0) -> np.ndarray:
    """Qo'ng'iroqsimon ton: asosiy + yuqori garmonikalar, tez boshlanib sekin so'nadi."""
    t = t_axis(seconds)
    tone = np.sin(2 * np.pi * f * t) + 0.35 * np.sin(2 * np.pi * 2 * f * t) + 0.12 * np.sin(2 * np.pi * 3.01 * f * t)
    attack = np.minimum(1.0, t / 0.005)
    return tone * attack * np.exp(-decay * t)


def pluck(f: float, seconds: float) -> np.ndarray:
    t = t_axis(seconds)
    tone = np.sin(2 * np.pi * f * t) + 0.25 * np.sin(2 * np.pi * 2 * f * t)
    return tone * np.minimum(1.0, t / 0.01) * np.exp(-3.5 * t)


def pad(f: float, seconds: float) -> np.ndarray:
    """Yumshoq akkord tovushi: biroz farq qiluvchi ikki sinus (iliq "chorus"), sekin kirib sekin chiqadi."""
    t = t_axis(seconds)
    tone = np.sin(2 * np.pi * f * t) + np.sin(2 * np.pi * f * 1.003 * t) + 0.3 * np.sin(2 * np.pi * 2 * f * t)
    env = np.minimum(1.0, t / 1.2) * np.minimum(1.0, (seconds - t) / 1.2)
    return tone * np.clip(env, 0, 1)


def place(buffer: np.ndarray, sound: np.ndarray, start: float, gain: float = 1.0, wrap: bool = False) -> None:
    i = int(start * RATE)
    end = i + len(sound)
    if end <= len(buffer):
        buffer[i:end] += gain * sound
    elif wrap:
        head = len(buffer) - i
        buffer[i:] += gain * sound[:head]
        buffer[: len(sound) - head] += gain * sound[head:]
    else:
        buffer[i:] += gain * sound[: len(buffer) - i]


def normalize(x: np.ndarray, peak: float) -> np.ndarray:
    return x / np.max(np.abs(x)) * peak


def correct() -> np.ndarray:
    out = np.zeros(int(0.45 * RATE))
    place(out, bell(freq("E6"), 0.4, 9), 0.0, 0.8)
    place(out, bell(freq("A6"), 0.35, 9), 0.08)
    return normalize(out, 0.5)


def wrong() -> np.ndarray:
    """Yumshoq, qo'rqitmaydigan: past ikki nota, pastga tushadi."""
    out = np.zeros(int(0.5 * RATE))
    place(out, pluck(freq("E4"), 0.3), 0.0)
    place(out, pluck(freq("C4"), 0.35), 0.13)
    return normalize(out, 0.35)


def success() -> np.ndarray:
    """Natija: quvnoq arpejio C–E–G–C va yuqorida yaltiroq."""
    out = np.zeros(int(1.6 * RATE))
    for i, note in enumerate(["C5", "E5", "G5", "C6"]):
        place(out, bell(freq(note), 0.9, 4), i * 0.11)
    place(out, bell(freq("E6"), 0.9, 4), 0.44, 0.7)
    place(out, bell(freq("G6"), 0.8, 5), 0.5, 0.5)
    for i in range(6):
        place(out, bell(freq("C7") * (1 + 0.05 * i), 0.2, 18), 0.6 + i * 0.07, 0.25)
    return normalize(out, 0.6)


def popper() -> np.ndarray:
    """Hushtak-paqildoq: qisqa shovqin portlashi."""
    t = t_axis(0.25)
    noise = rng.standard_normal(len(t))
    # Oddiy past-o'tkazuvchi filtr (yumshoqroq "paq").
    smooth = np.convolve(noise, np.ones(6) / 6, mode="same")
    return smooth * np.exp(-28 * t)


def celebrate() -> np.ndarray:
    """Zo'r natija: ikki paqildoq + fanfara (C–E–G, keyin baland C akkordi)."""
    out = np.zeros(int(2.4 * RATE))
    place(out, popper(), 0.0, 1.0)
    place(out, popper(), 0.12, 0.8)
    for i, note in enumerate(["G4", "C5", "E5", "G5"]):
        place(out, bell(freq(note), 0.6, 5), 0.25 + i * 0.1, 0.8)
    for note in ["C5", "E5", "G5", "C6"]:
        place(out, bell(freq(note), 1.6, 2.2), 0.7, 0.55)
    for i in range(10):
        place(out, bell(freq("E7") * (1 + 0.04 * (i % 5)), 0.15, 20), 0.8 + i * 0.09, 0.2)
    return normalize(out, 0.65)


def calm_music() -> np.ndarray:
    """Sokin fon musiqasi: 4 akkord × 8 soniya = 32 soniyalik uzluksiz halqa (oxiri boshiga tutashadi)."""
    bar = 8.0
    length = 4 * bar
    out = np.zeros(int(length * RATE))
    chords = [
        ["C3", "G3", "E4", "B4"],
        ["A2", "E3", "C4", "G4"],
        ["F2", "C3", "A3", "E4"],
        ["G2", "D3", "B3", "E4"],
    ]
    arps = [
        ["E5", "G5", "B5", "G5", "C6", "B5", "G5", "E5"],
        ["C5", "E5", "G5", "E5", "A5", "G5", "E5", "C5"],
        ["A4", "C5", "E5", "C5", "F5", "E5", "C5", "A4"],
        ["B4", "D5", "G5", "D5", "E5", "D5", "B4", "G4"],
    ]
    for i, chord in enumerate(chords):
        for note in chord:
            place(out, pad(freq(note), bar + 1.5), i * bar, 0.18, wrap=True)
        for j, note in enumerate(arps[i]):
            place(out, pluck(freq(note), 1.6), i * bar + j * 1.0, 0.22, wrap=True)
    return normalize(out, 0.4)


def write_ogg(samples: np.ndarray, target: pathlib.Path, quality: int) -> None:
    pcm = (np.clip(samples, -1, 1) * 32767).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix=".wav") as tmp:
        with wave.open(tmp.name, "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(RATE)
            w.writeframes(pcm.tobytes())
        subprocess.run(
            ["ffmpeg", "-y", "-loglevel", "error", "-i", tmp.name, "-c:a", "libvorbis", "-q:a", str(quality), str(target)],
            check=True,
        )


def main() -> None:
    out_dir = pathlib.Path(sys.argv[1])
    out_dir.mkdir(parents=True, exist_ok=True)
    sounds = {
        "sfx_correct": (correct(), 4),
        "sfx_wrong": (wrong(), 4),
        "sfx_success": (success(), 4),
        "sfx_celebrate": (celebrate(), 4),
        "music_calm": (calm_music(), 2),
    }
    for name, (samples, quality) in sounds.items():
        target = out_dir / f"{name}.ogg"
        write_ogg(samples, target, quality)
        print(f"{target}: {len(samples) / RATE:.1f} s, {target.stat().st_size // 1024} KB")


if __name__ == "__main__":
    main()
