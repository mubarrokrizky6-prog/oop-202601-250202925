
import pygame
import sys

pygame.init()

# Membuat layar
layar = pygame.display.set_mode((900, 700))
pygame.display.set_caption("Rumah 2D - Algoritma Bresenham")

PUTIH = (255, 255, 255)
HITAM = (0, 0, 0)
MERAH = (255, 0, 0)
KUNING = (255, 220, 0)
BIRU = (0, 100, 255)

# Pengaturan koordinat
skala = 40
ox = 80
oy = 580

def koordinat(x, y):
    return (ox + x * skala, oy - y * skala)

# Algoritma Bresenham Line
def bresenham_garis(x1, y1, x2, y2, warna):
    dx = abs(x2 - x1)
    dy = abs(y2 - y1)

    sx = 1 if x1 < x2 else -1
    sy = 1 if y1 < y2 else -1

    err = dx - dy

    while True:
        if 0 <= x1 < 900 and 0 <= y1 < 700:
            layar.set_at((x1, y1), warna)

        if x1 == x2 and y1 == y2:
            break

        e2 = 2 * err

        if e2 > -dy:
            err -= dy
            x1 += sx

        if e2 < dx:
            err += dx
            y1 += sy

# Menggambar garis berdasarkan koordinat
def garis_koordinat(p1, p2, warna):
    x1, y1 = koordinat(*p1)
    x2, y2 = koordinat(*p2)
    bresenham_garis(x1, y1, x2, y2, warna)

# Algoritma Bresenham Circle
def bresenham_lingkaran(cx, cy, r, warna):
    x = 0
    y = r
    p = 3 - 2 * r

    while x <= y:
        titik = [
            (cx+x, cy+y), (cx-x, cy+y),
            (cx+x, cy-y), (cx-x, cy-y),
            (cx+y, cy+x), (cx-y, cy+x),
            (cx+y, cy-x), (cx-y, cy-x)
        ]

        for tx, ty in titik:
            if 0 <= tx < 900 and 0 <= ty < 700:
                layar.set_at((tx, ty), warna)

        if p < 0:
            p = p + 4 * x + 6
        else:
            p = p + 4 * (x - y) + 10
            y -= 1

        x += 1

# Titik koordinat rumah
badan = [
    (6, 4), (14, 4),
    (14, 12), (6, 12)
]

atap = [
    (5, 12), (15, 12), (10, 18)
]

# Program utama
while True:
    for event in pygame.event.get():
        if event.type == pygame.QUIT:
            pygame.quit()
            sys.exit()

    layar.fill(PUTIH)

    # Menggambar badan rumah
    pygame.draw.polygon(
        layar, KUNING,
        [koordinat(x, y) for x, y in badan]
    )

    for i in range(4):
        garis_koordinat(
            badan[i], badan[(i+1) % 4], HITAM
        )

    # Menggambar atap rumah
    pygame.draw.polygon(
        layar, MERAH,
        [koordinat(x, y) for x, y in atap]
    )

    for i in range(3):
        garis_koordinat(
            atap[i], atap[(i+1) % 3], HITAM
        )

    # Menggambar jendela lingkaran
    pusat = koordinat(10, 8)
    radius = 2 * skala

    pygame.draw.circle(layar, BIRU, pusat, radius)

    bresenham_lingkaran(
        pusat[0], pusat[1], radius, HITAM
    )

    pygame.display.update()
