package aoc

import chisel3._
import circt.stage.ChiselStage

object Generate {
  def main(args: Array[String]): Unit = {

    val gridLength = args match {
      case Array("-w", value) => value.toInt
      case _ => throw new IllegalArgumentException(
        "Usage: runMain aoc.Generate -w <width>"
      )
    }

    ChiselStage.emitSystemVerilogFile(
      new Top(gridLength),
      Array("--target-dir", "generated"),
      firtoolOpts = Array("-O=debug")
      )
  }
}