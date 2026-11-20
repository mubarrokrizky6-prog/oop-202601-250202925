
import matplotlib.pyplot as plt

# Algoritma Bresenham untuk garis
def bresenham(x1, y1, x2, y2):

    dx = abs(x2 - x1)
    dy = abs(y2 - y1)

    sx = 1 if x1 < x2 else -1
    sy = 1 if y1 < y2 else -1

    err = dx - dy

    x = x1
    y = y1

    x_pixel = []
    y_pixel = []

    while True:
        x_pixel.append(x)
        y_pixel.append(y)

        if x == x2 and y == y2:
            break

        e2 = 2 * err

        if e2 > -dy:
            err = err - dy
            x = x + sx

        if e2 < dx:
            err = err + dx
            y = y + sy

    return x_pixel, y_pixel


# Koordinat badan rumah
A = (4, 1)
B = (8, 1)
C = (8, 5)
D = (4, 5)

# Koordinat atap rumah
E = (3, 5)
F = (9, 5)
G = (6, 8)

# Koordinat jendela
pusat_x = 6
pusat_y = 3
radius = 1


# Sisi badan rumah
badan = [
    (A, B),
    (B, C),
    (C, D),
    (D, A)
]

# Sisi atap rumah
atap = [
    (E, F),
    (F, G),
    (G, E)
]


# Menggambar badan rumah
plt.fill(
    [4, 8, 8, 4],
    [1, 1, 5, 5],
    color='yellow'
)

for titik_awal, titik_akhir in badan:

    x_pixel, y_pixel = bresenham(
        titik_awal[0], titik_awal[1],
        titik_akhir[0], titik_akhir[1]
    )

    plt.plot(
        x_pixel,
        y_pixel,
        color='black',
        linewidth=2
    )


# Menggambar atap rumah
plt.fill(
    [3, 9, 6],
    [5, 5, 8],
    color='red'
)

for titik_awal, titik_akhir in atap:

    x_pixel, y_pixel = bresenham(
        titik_awal[0], titik_awal[1],
        titik_akhir[0], titik_akhir[1]
    )

    plt.plot(
        x_pixel,
        y_pixel,
        color='black',
        linewidth=2
    )


# Algoritma Bresenham Circle
def lingkaran(cx, cy, r):

    skala = 40

    R = r * skala

    x = 0
    y = R

    p = 3 - 2 * R

    batas = {}

    while x <= y:

        titik = [
            (x, y), (-x, y),
            (x, -y), (-x, -y),
            (y, x), (-y, x),
            (y, -x), (-y, -x)
        ]

        for tx, ty in titik:

            batas[ty] = max(
                batas.get(ty, 0),
                abs(tx)
            )

        if p < 0:
            p = p + 4 * x + 6

        else:
            p = p + 4 * (x - y) + 10
            y = y - 1

        x = x + 1

    # Mengisi bagian dalam lingkaran
    x_pixel = []
    y_pixel = []

    for dy in range(-R, R + 1):

        xmax = batas[dy]

        for dx in range(-xmax, xmax + 1):

            x_pixel.append(cx + dx / skala)
            y_pixel.append(cy + dy / skala)

    return x_pixel, y_pixel


# Menggambar jendela lingkaran

# Menggambar jendela lingkaran

# Isi lingkaran warna biru
x_pixel, y_pixel = lingkaran(
    pusat_x,
    pusat_y,
    radius
)

plt.scatter(
    x_pixel,
    y_pixel,
    color='blue',
    s=10,
    marker='o'
)

# Garis tepi lingkaran warna hitam
def garis_tepi_lingkaran(cx, cy, r):

    skala = 40
    R = r * skala

    x = 0
    y = R
    p = 3 - 2 * R

    titik_tepi = set()

    while x <= y:

        titik = [
            (x, y), (-x, y),
            (x, -y), (-x, -y),
            (y, x), (-y, x),
            (y, -x), (-y, -x)
        ]

        for tx, ty in titik:
            titik_tepi.add((
                cx + tx / skala,
                cy + ty / skala
            ))

        if p < 0:
            p = p + 4 * x + 6
        else:
            p = p + 4 * (x - y) + 10
            y = y - 1

        x = x + 1

    return titik_tepi


tepi = garis_tepi_lingkaran(
    pusat_x,
    pusat_y,
    radius
)

plt.scatter(
    [t[0] for t in tepi],
    [t[1] for t in tepi],
    color='black',
    s=10
)


# Tampilan koordinat
plt.grid(True)
plt.axis('equal')

plt.xlim(2, 10)
plt.ylim(0, 9)

plt.xlabel('X')
plt.ylabel('Y')

plt.title('Rumah 2D Menggunakan Algoritma Bresenham')

plt.show()
