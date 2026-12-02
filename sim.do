cd C:/questa_projects/AoC2026
set workPath [file normalize work]

if {[file isdirectory work]} {
    vdel -lib $workPath -all
}


vlib $workPath
vmap work $workPath

do prepare_filelist.do
vlog -F generated/filelist_questa.f

vlog sim/tb.sv

vopt +acc tb -o top_op
vsim -sv_seed random -assertdebug top_op
do C:/questa_projects/AoC2026/wave.do
# atv log -asserts -enable /ahb2apb_tb/dut/ahb2apb_sva_instance/*
run -all