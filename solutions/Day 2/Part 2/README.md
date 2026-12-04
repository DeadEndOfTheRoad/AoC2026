# Day 2 - Fulminating Farmland - Part 1

## How to run

Put the input you want to test in `inputs/input.txt`.

From the project root, run this in PowerShell:

```powershell
py convert.py
```

Set `InputReader`'s memory depth to the number printed by `convert.py`.
Set `InputReader`'s `inputWidth`to 8 

```powershell
py zero.py 6
sbt "runMain aoc.Generate"
vsim -do sim.do
```
