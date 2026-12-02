import argparse

parser = argparse.ArgumentParser()
parser.add_argument("byte_count", type=int)
parser.add_argument("-b", "--byte", type=lambda s: int(s, 16), default=0,
                    help="Hex byte to repeat (default: 00)")
args = parser.parse_args()

if args.byte_count < 0:
    parser.error("byte_count must be nonnegative")
if not 0 <= args.byte <= 0xFF:
    parser.error("--byte must be between 00 and FF")

byte = f"{args.byte:02X}"

with open("inputs/count_zero.hex", "w", encoding="ascii") as f:
    for offset in range(0, args.byte_count, 8):
        f.write(" ".join([byte] * min(8, args.byte_count - offset)) + "\n")