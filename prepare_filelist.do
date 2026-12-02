set f [open generated/filelist.f r]
set contents [read $f]
close $f

set contents [string map [list "\\" "/"] $contents]

set f [open generated/filelist_questa.f w]
puts $f $contents
close $f