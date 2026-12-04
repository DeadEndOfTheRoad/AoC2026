
with open("inputs/input.txt", "rb") as f:
    data = f.read().replace(b"\r", b"")

# Remove trailing newline(s)
data = data.rstrip(b"\n")

# Each input line becomes one memory word
rows = data.split(b"\n") if data else []

# Ensure the matrix is rectangular
if rows and any(len(row) != len(rows[0]) for row in rows):
    raise ValueError("All input rows must have the same width")

with open("inputs/input.hex", "w") as f:
    for row in rows:
        f.write(row.hex() + "\n")

    # EOF marker as its own memory word
    f.write("ff\n")

depth = len(rows) + 1

print(f"Set depth to {depth}")