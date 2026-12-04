# Day 3 - Foggy Forest - Part 1

## How to run

Put the input you want to test in `inputs/input.txt`.

From the project root, run this in PowerShell:

```powershell
py convert.py -w 141
```

Set `InputReader`'s memory depth to the number printed by `convert.py`.

```powershell
sbt "runMain aoc.Generate -w 141"
vsim -do sim.do
```
