with open("inputs/input.txt", "rb") as f:
    data = f.read().replace(b"\r", b"") + b"\xff"

with open("inputs/input.hex", "w") as f:
    for i in range(0, len(data), 8):
        f.write(data[i:i + 8].hex(" ") + "\n")

print(f"Set depth to {len(data)}")