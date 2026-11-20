def flood_fill(image, x, y, warna_baru):
    print("=== PROGRAM FLOOD FILL ===")

    tinggi = len(image)
    lebar = len(image[0])

    print("Tinggi gambar:", tinggi)
    print("Lebar gambar:", lebar)
    print("Titik awal:", (x, y))

    warna_awal = image[y][x]

    print("Warna awal:", warna_awal)
    print("Warna baru:", warna_baru)

    if warna_awal == warna_baru:
        print("Warna sama, tidak ada perubahan.")
        return image

    stack = [(x, y)]

    print("Stack awal:", stack)

    langkah = 1

    while stack:
        print("\nLangkah ke-", langkah)

        px, py = stack.pop()

        print("Mengambil titik dari stack:", (px, py))

        if not (0 <= px < lebar and 0 <= py < tinggi):
            print("Titik di luar batas gambar.")
            langkah += 1
            continue

        if image[py][px] != warna_awal:
            print("Warna tidak sesuai, dilewati.")
            langkah += 1
            continue

        image[py][px] = warna_baru

        print("Titik diwarnai:", (px, py))
        print("Gambar sekarang:")

        for baris in image:
            print(baris)

        stack.extend([
            (px + 1, py),
            (px - 1, py),
            (px, py + 1),
            (px, py - 1)
        ])

        print("Isi stack:", stack)

        langkah += 1

    print("\n=== FLOOD FILL SELESAI ===")

    return image


gambar = [
    [0, 0, 0, 0, 0],
    [0, 1, 1, 1, 0],
    [0, 1, 1, 1, 0],
    [0, 1, 1, 1, 0],
    [0, 0, 0, 0, 0]
]

print("Gambar sebelum diubah:")
for baris in gambar:
    print(baris)

hasil = flood_fill(gambar, 2, 1, 2)

print("\nGambar setelah diubah:")
for baris in hasil:
    print(baris)