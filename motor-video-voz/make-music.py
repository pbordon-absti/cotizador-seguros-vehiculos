"""Genera un colchon musical suave para los videos.

Acordes Am - F - C - G en pad de senos con armonicos, ataque y caida lentos, sin
perceusion. Se mezcla muy abajo de la voz. 16 bits, 44.1 kHz, estereo.

Uso:
    python make-music.py                  # music.wav de 7 minutos, al lado del script
    python make-music.py --duracion 300   # 5 minutos
    python make-music.py --salida otra.wav

Necesita numpy:  python -m pip install numpy
"""

import argparse
import wave
from pathlib import Path

import numpy as np

RATE = 44100
CHORD_SECONDS = 4.0
CROSSFADE = 0.8

# Frecuencias (Hz) de cada acorde.
CHORDS = [
    [220.00, 261.63, 329.63],  # A menor
    [174.61, 220.00, 261.63],  # F mayor
    [261.63, 329.63, 392.00],  # C mayor
    [196.00, 246.94, 293.66],  # G mayor
]


def main() -> None:
    parser = argparse.ArgumentParser(description="Genera el colchon musical de los videos.")
    parser.add_argument(
        "--duracion",
        type=float,
        default=420.0,
        help="Segundos de musica (por defecto 420, alcanza para ~7 minutos de video).",
    )
    parser.add_argument(
        "--salida",
        type=Path,
        default=Path(__file__).with_name("music.wav"),
        help="Archivo WAV de salida (por defecto music.wav al lado del script).",
    )
    args = parser.parse_args()

    duration = max(1.0, args.duracion)
    output = args.salida if args.salida.is_absolute() else Path.cwd() / args.salida

    total = int(duration * RATE)
    music = np.zeros(total, dtype=np.float64)
    chord_samples = int(CHORD_SECONDS * RATE)
    fade_samples = int(CROSSFADE * RATE)
    step = chord_samples - fade_samples

    for index, chord in enumerate(CHORDS * 1000):
        start = index * step
        if start >= total:
            break
        length = min(chord_samples, total - start)
        t = np.arange(length) / RATE
        voice = np.zeros(length)
        for freq in chord:
            voice += 0.5 * np.sin(2 * np.pi * freq * t)
            voice += 0.18 * np.sin(2 * np.pi * freq * 2 * t)
            voice += 0.07 * np.sin(2 * np.pi * freq * 3 * t)
        # Ataque y caida lentos, con una respiracion muy suave.
        attack = np.minimum(1.0, t / 0.9)
        release = np.minimum(1.0, (length / RATE - t) / 1.2)
        breathe = 0.9 + 0.1 * np.sin(2 * np.pi * 0.08 * t)
        voice *= np.clip(attack, 0, 1) * np.clip(release, 0, 1) * breathe
        music[start : start + length] += voice

    # Filtro de un polo para suavizar los agudos.
    alpha = 0.22
    filtered = np.zeros_like(music)
    previous = 0.0
    for i in range(0, total, 4096):
        block = music[i : i + 4096]
        out = np.zeros_like(block)
        for j, sample in enumerate(block):
            previous = previous + alpha * (sample - previous)
            out[j] = previous
        filtered[i : i + 4096] = out

    # Eco corto y estereo leve.
    delay = int(0.18 * RATE)
    wet = filtered.copy()
    wet[delay:] += 0.25 * filtered[:-delay]
    left = wet
    right = np.roll(wet, 220)
    stereo = np.stack([left, right], axis=1)

    # Fade general y normalizacion a un nivel bajo.
    fade = int(2.0 * RATE)
    stereo[:fade] *= np.linspace(0, 1, fade)[:, None]
    stereo[-fade:] *= np.linspace(1, 0, fade)[:, None]
    peak = np.max(np.abs(stereo)) or 1.0
    stereo = stereo / peak * 0.35
    pcm = (stereo * 32767).astype(np.int16)

    output.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(output), "wb") as handle:
        handle.setnchannels(2)
        handle.setsampwidth(2)
        handle.setframerate(RATE)
        handle.writeframes(pcm.tobytes())

    print(f"{output} - {round(duration, 1)} s")


if __name__ == "__main__":
    main()
