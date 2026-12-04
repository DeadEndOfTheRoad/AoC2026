package aoc

import chisel3._
import chisel3.util._

class Top extends Module {
  val io = IO(new Bundle {
    val out = Decoupled(UInt(128.W))
  })

  val inputReader = Module(new InputReader)
  val parser = Module(new Parser)
  val solver = Module(new Solver)

  parser.io.in <> inputReader.io.out


  //io.out <> parser.io.out
  //io.done := parser.io.done


  solver.io.in <> parser.io.out
  solver.io.done := parser.io.done
  io.out <> solver.io.out


}