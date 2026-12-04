onerror {resume}
quietly WaveActivateNextPane {} 0
add wave -noupdate /tb/dut/solver/clock
add wave -noupdate /tb/dut/solver/reset
add wave -noupdate /tb/dut/solver/state
add wave -noupdate /tb/dut/solver/rowIdx
add wave -noupdate /tb/dut/solver/colIdx
add wave -noupdate /tb/dut/solver/diagIdx
add wave -noupdate /tb/dut/solver/validIdx
add wave -noupdate -radix binary /tb/dut/solver/row
add wave -noupdate -radix binary /tb/dut/solver/col
add wave -noupdate -radix binary /tb/dut/solver/diag
add wave -noupdate /tb/dut/solver/prevRowIdx
add wave -noupdate /tb/dut/solver/prevColIdx
add wave -noupdate -radix binary /tb/dut/solver/validLines
add wave -noupdate -radix binary /tb/dut/solver/sRow
add wave -noupdate -radix binary /tb/dut/solver/sCol
add wave -noupdate -radix binary /tb/dut/solver/sDiag
add wave -noupdate -radix binary /tb/dut/solver/squaresFound
add wave -noupdate /tb/dut/solver/validFound
add wave -noupdate -radix decimal /tb/dut/solver/sum
TreeUpdate [SetDefaultTree]
WaveRestoreCursors {{Cursor 1} {180303 ps} 0}
quietly wave cursor active 1
configure wave -namecolwidth 150
configure wave -valuecolwidth 100
configure wave -justifyvalue left
configure wave -signalnamewidth 1
configure wave -snapdistance 10
configure wave -datasetprefix 0
configure wave -rowmargin 4
configure wave -childrowmargin 2
configure wave -gridoffset 0
configure wave -gridperiod 1
configure wave -griddelta 40
configure wave -timeline 0
configure wave -timelineunits ps
update
WaveRestoreZoom {0 ps} {341250 ps}
