import argparse

parser = argparse.ArgumentParser()
parser.add_argument("word_count", type=int)
parser.add_argument(
    "-b", "--byte", dest="word",
    type=lambda s: int(s, 16),
    default=0,
    help="16-bit hex word to repeat (default: 0000)",
)
args = parser.parse_args()

if args.word_count < 0:
    parser.error("word_count must be nonnegative")
if not 0 <= args.word <= 0xFFFF:
    parser.error("fill value must be between 0000 and FFFF")

word = f"{args.word:04X}"

with open("inputs/count_zero.hex", "w", encoding="ascii") as f:
    for offset in range(0, args.word_count, 8):
        f.write(" ".join([word] * min(8, args.word_count - offset)) + "\n")