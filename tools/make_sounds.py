"""Creates the game's sound effects and background music from scratch.

Needs Python with numpy. Run from the project folder: python tools/make_sounds.py
Everything is synthesized here, so the files have no outside licence.
"""
import os
import wave
import numpy as np

RATE = 44100
OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "sfx")
rng = np.random.default_rng(7)
NOTE = {n: 440 * 2 ** ((i - 9) / 12) for i, n in enumerate(
    "C4 Cs4 D4 Ds4 E4 F4 Fs4 G4 Gs4 A4 As4 B4 C5 Cs5 D5 Ds5 E5 F5 Fs5 G5 Gs5 A5".split())}


def t(sec):
    return np.arange(int(sec * RATE)) / RATE


def bell(freq, sec, decay=4.0):
    x = t(sec)
    parts = [(1, 1), (2.01, .5), (2.99, .28), (4.2, .16), (5.43, .08)]
    return sum(a * np.sin(2 * np.pi * freq * m * x) * np.exp(-decay * (1 + .5 * m) * x) for m, a in parts)


def pluck(freq, sec, damp=.996):
    """Karplus-Strong string."""
    n = int(RATE / freq)
    buf = rng.uniform(-1, 1, n)
    out = np.empty(int(sec * RATE))
    for start in range(0, len(out), n):
        part = out[start:start + n]
        part[:] = buf[:len(part)]
        buf = damp * .5 * (buf + np.roll(buf, 1))
    return out


def noise(sec, low, high):
    """Noise limited to a frequency band."""
    n = int(sec * RATE)
    spec = np.fft.rfft(rng.normal(size=n))
    f = np.fft.rfftfreq(n, 1 / RATE)
    spec *= np.exp(-((np.log2(np.maximum(f, 1)) - np.log2((low * high) ** .5)) / (np.log2(high / low) / 2)) ** 2)
    out = np.fft.irfft(spec, n)
    return out / np.abs(out).max()


def swell(sec, peak=.35):
    x = np.linspace(0, 1, int(sec * RATE))
    return np.where(x < peak, x / peak, (1 - x) / (1 - peak)) ** 2


def drum(freq, sec, decay=9):
    x = t(sec)
    return np.sin(2 * np.pi * (freq * x + freq * .06 * (1 - np.exp(-30 * x)))) * np.exp(-decay * x)


def mix(sec, *layers):
    """Adds (start, gain, samples) layers."""
    out = np.zeros(int(sec * RATE))
    for start, gain, s in layers:
        i = int(start * RATE)
        s = s[:len(out) - i]
        out[i:i + len(s)] += gain * s
    return out


def save(name, s, peak, rate=RATE):
    s = s / np.abs(s).max() * peak
    fade = int(.004 * RATE)
    s[:fade // 4] *= np.linspace(0, 1, fade // 4)
    s[-fade:] *= np.linspace(1, 0, fade)
    if rate != RATE:
        s = s[::RATE // rate]
    with wave.open(os.path.join(OUT, name + ".wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes((s * 32767).astype("<i2").tobytes())


save("draw", noise(.2, 1800, 7000) * swell(.2, .25), .35)
save("play", mix(.4, (0, .5, noise(.14, 900, 5000) * swell(.14)), (.1, 1, drum(130, .3, 16))), .55)
save("discard", noise(.28, 500, 2600) * swell(.28, .15), .35)
save("equip", mix(.7, (0, 1, bell(NOTE["A5"], .6, 6)), (.07, .7, bell(NOTE["D5"] * 2, .6, 7))), .4)
save("modifier", mix(.5, (0, 1, pluck(NOTE["D5"], .5, .985)), (.07, 1, pluck(NOTE["A5"], .4, .985))), .45)
save("turn", mix(1.4, (0, 1, bell(NOTE["D4"], 1.4, 2.4)), (.16, .8, bell(NOTE["A4"], 1.2, 2.6))), .45)
save("challenge", mix(1.0, (0, 1, drum(70, .7, 6)), (.02, .5, bell(1370, .8, 5)), (.05, .4, bell(1893, .8, 6)),
                      (0, .4, noise(.12, 2000, 9000) * swell(.12, .05))), .65)
save("success", mix(1.0, *[(i * .08, 1, pluck(NOTE[n], .9, .994)) for i, n in enumerate(["D4", "Fs4", "A4", "D5"])]), .5)
save("fail", mix(.9, (0, 1, pluck(NOTE["F4"] / 2, .8, .992)), (.16, 1, pluck(NOTE["Cs4"] / 2, .7, .992)),
                 (.16, .5, drum(60, .6, 7))), .5)
save("destroy", mix(.9, (0, 1, drum(52, .9, 6)), (0, .7, noise(.5, 150, 2200) * np.exp(-9 * t(.5)))), .65)
save("steal", mix(.7, (0, .6, noise(.45, 700, 6000) * swell(.45, .8)), (.36, .8, pluck(NOTE["Gs4"], .33, .985))), .45)
save("victory", mix(3.4, *[(s, 1, pluck(NOTE[n], 2.2, .997)) for s, n in
                          [(0, "D4"), (.18, "Fs4"), (.36, "A4"), (.54, "D5"), (.95, "G4"), (.95, "B4"), (1.35, "A4"),
                           (1.35, "D5"), (1.35, "Fs5")]],
                    (0, .8, drum(73, 1, 4)), (1.35, 1, drum(73, 1.6, 3)), (1.35, .4, bell(NOTE["D5"], 2, 1.6))), .6)


# Background music: a slow D minor progression with a soft pad and sparse plucks.
def music():
    bar = 4.0
    chords = [["D4", "F4", "A4"], ["As4", "D4", "F4"], ["F4", "A4", "C5"], ["C4", "E4", "G4"],
              ["D4", "F4", "A4"], ["G4", "As4", "D5"], ["A4", "Cs5", "E4"], ["D4", "F4", "A4"]]
    total = bar * len(chords)
    out = np.zeros(int(total * RATE))

    def add(start, s):  # wraps around, so the end flows into the start
        i = (int(start * RATE) + np.arange(len(s))) % len(out)
        np.add.at(out, i, s)

    for b, chord in enumerate(chords):
        x = t(bar + 2)
        env = np.minimum(1, x / 1.6) * np.minimum(1, (bar + 2 - x) / 2)
        for n in chord:
            f = NOTE[n] / 2
            add(b * bar, .16 * env * (np.sin(2 * np.pi * f * x) + .6 * np.sin(2 * np.pi * f * 1.004 * x)
                                      + .2 * np.sin(4 * np.pi * f * x)))
        add(b * bar, .2 * env * np.sin(2 * np.pi * NOTE[chord[0]] / 4 * x))
        for step in [0, 1.5, 2.5] if b % 2 else [0, 1, 2, 3]:
            add(b * bar + step, .22 * pluck(NOTE[chord[int(step) % 3]], 2.5, .996))
    return out


loop = music()
spec = np.fft.rfft(loop)
spec[np.fft.rfftfreq(len(loop), 1 / RATE) > 7000] = 0  # safe to halve the sample rate
loop = np.fft.irfft(spec, len(loop))
loop = (loop / np.abs(loop).max() * .5)[::2]
with wave.open(os.path.join(OUT, "music.wav"), "wb") as w:
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(RATE // 2)
    w.writeframes((loop * 32767).astype("<i2").tobytes())
