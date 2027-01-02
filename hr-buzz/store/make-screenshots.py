#!/usr/bin/env python3
"""Builds the captioned phone screenshots for the Play listing, one set per listing language.

usage: python3 -I store/make-screenshots.py OUT_DIR
  OUT_DIR/<locale>/<locale>-1-alarm.png ... <locale>-5-watch.png, 1080x1920 (9:16, as Play asks for promotion)

The screens are the real ones in store/listing/screenshots and store/listing/wear, which are in
English. Only the strap's serial number is painted over.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1]
W, H = 1080, 1920
BG, TEXT, TEXT2, RED = (0x1B, 0x0B, 0x0D), (0xFF, 0xFF, 0xFF), (0xC9, 0xB9, 0xBB), (0xE5, 0x39, 0x35)
BOLD = "/usr/share/fonts/google-noto/NotoSans-Bold.ttf"
REGULAR = "/usr/share/fonts/google-noto/NotoSans-Regular.ttf"

# (caption, line under it) for: alarm, live, zones, route, watch
COPY = {
    "en-GB": [("Beeps when your heart rate passes your limit", "Polar, Garmin, Wahoo and other Bluetooth straps"),
              ("Big live numbers in zone colours", "Screen off, phone in your pocket? It talks"),
              ("See your time in every zone", "No account, no ads, no analytics"),
              ("Route, pace and kilometre splits", "Export to Strava or Garmin Connect"),
              ("On your Wear OS watch too", "Uses the watch's own sensor, no strap needed")],
    "de-DE": [("Piept, wenn dein Puls deine Grenze überschreitet", "Polar, Garmin, Wahoo und andere Bluetooth-Gurte"),
              ("Große Live-Werte in Zonenfarben", "Display aus, Handy in der Tasche? Es spricht"),
              ("Deine Zeit in jeder Zone", "Kein Konto, keine Werbung, keine Nutzungsanalyse"),
              ("Route, Tempo und Kilometer-Splits", "Export für Strava oder Garmin Connect"),
              ("Auch auf deiner Wear-OS-Uhr", "Mit dem Sensor der Uhr, ganz ohne Gurt")],
    "es-ES": [("Pita cuando tu pulso supera tu límite", "Bandas Polar, Garmin, Wahoo y otras Bluetooth"),
              ("Números grandes con el color de cada zona", "¿Pantalla apagada y móvil en el bolsillo? Te habla"),
              ("Tu tiempo en cada zona", "Sin cuenta, sin anuncios, sin analíticas"),
              ("Recorrido, ritmo y parciales", "Exporta a Strava o Garmin Connect"),
              ("También en tu reloj Wear OS", "Con el sensor del reloj, sin banda")],
    "fr-FR": [("Bipe quand votre cœur dépasse votre limite", "Ceintures Polar, Garmin, Wahoo et autres Bluetooth"),
              ("De grands chiffres aux couleurs des zones", "Écran éteint, téléphone en poche ? Il vous parle"),
              ("Votre temps dans chaque zone", "Sans compte ni publicité, aucun suivi d'usage"),
              ("Parcours, allure et temps au kilomètre", "Export vers Strava ou Garmin Connect"),
              ("Aussi sur votre montre Wear OS", "Avec le capteur de la montre, sans ceinture")],
    "it-IT": [("Suona quando il battito supera il tuo limite", "Fasce Polar, Garmin, Wahoo e altre Bluetooth"),
              ("Numeri grandi nei colori delle zone", "Schermo spento e telefono in tasca? Ti parla"),
              ("Il tuo tempo in ogni zona", "Niente account, pubblicità o analisi d'uso"),
              ("Percorso, passo e parziali", "Esporta verso Strava o Garmin Connect"),
              ("Anche sul tuo orologio Wear OS", "Con il sensore dell'orologio, senza fascia")],
}
NAMES = ["1-alarm", "2-live", "3-zones", "4-route", "5-watch"]


def wrap(draw, text, font, width):
    lines, line = [], ""
    for word in text.split(" "):
        trial = f"{line} {word}".strip()
        if line and draw.textlength(trial, font=font) > width:
            lines.append(line)
            line = word
        else:
            line = trial
    return lines + [line]


def frame(caption, under):
    """A page with its words, and the y below them."""
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((80, 92, 160, 102), 5, fill=RED)
    size = 72
    while len(lines := wrap(d, caption, big := ImageFont.truetype(BOLD, size), W - 160)) > 2:
        size -= 2
    y = 124
    for line in lines:
        d.text((80, y), line, font=big, fill=TEXT)
        y += int(size * 1.22)
    small = 38
    while d.textlength(under, font=(f := ImageFont.truetype(REGULAR, small))) > W - 160:
        small -= 1
    d.text((80, y + 14), under, font=f, fill=TEXT2)
    return img


def paste_screen(img, screen, top=420, width=920):
    screen = screen.resize((width, round(screen.height * width / screen.width)), Image.LANCZOS)
    mask = Image.new("L", screen.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, *screen.size), 56, fill=255)
    x = (W - width) // 2
    ImageDraw.Draw(img).rounded_rectangle((x - 6, top - 6, x + width + 6, top + screen.height + 6), 62, fill=(0x4A, 0x2A, 0x2D))
    img.paste(screen, (x, top), mask)


def paste_watch(img, face, cx, cy, size):
    face = face.resize((size, size), Image.LANCZOS)
    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 4, size * 4), fill=255)
    r = size // 2
    ImageDraw.Draw(img).ellipse((cx - r - 26, cy - r - 26, cx + r + 26, cy + r + 26), fill=(0x4A, 0x2A, 0x2D))
    img.paste(face, (cx - r, cy - r), mask.resize((size, size), Image.LANCZOS))


def source(*path):
    return Image.open(os.path.join(HERE, "listing", *path)).convert("RGB")


home = source("screenshots", "home.png")
# The strap's serial number, on a flat card.
ImageDraw.Draw(home).rectangle((848, 540, 1100, 608), fill=home.getpixel((1180, 570)))
phone = [home, source("screenshots", "training.png"), source("screenshots", "summary.png"), source("screenshots", "route.png")]
live, start = source("wear", "2-live-in-zone.png"), source("wear", "1-start.png")

for locale, copy in COPY.items():
    os.makedirs(os.path.join(OUT, locale), exist_ok=True)
    for index, (caption, under) in enumerate(copy):
        img = frame(caption, under)
        if index < 4:
            paste_screen(img, phone[index])
        else:
            paste_watch(img, live, 450, 830, 700)
            paste_watch(img, start, 720, 1530, 560)
        img.save(os.path.join(OUT, locale, f"{locale}-{NAMES[index]}.png"), optimize=True)
print("done")
