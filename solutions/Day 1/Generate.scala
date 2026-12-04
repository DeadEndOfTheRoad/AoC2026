package aoc

import circt.stage.ChiselStage

object Generate extends App {
  ChiselStage.emitSystemVerilogFile(
    new Top(),
    Array("--target-dir", "generated"),
    firtoolOpts = Array("-O=debug")
  )
}