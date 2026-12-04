package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class Top(gridLength: Int = 5) extends Module {
  val io = IO(new Bundle {
    val out = Output(UInt(128.W))
    val done = Output(Bool())
  })

  val inputReader = Module(new InputReader(gridLength*8))
  val parser = Module(new Parser(gridLength))
  val solver = Module(new Solver(gridLength))

  parser.io.in <> inputReader.io.out
  parser.io.in_done := inputReader.io.done

  solver.io.in_done := parser.io.done
  io.done := solver.io.done
  io.out := solver.io.out
  
  val matrix = Reg(Vec(gridLength, UInt(gridLength.W)))
  when(parser.io.writeEnable) {
    matrix(parser.io.writeRowAddr) := parser.io.writeData
  }

  solver.io.readRowData := matrix(solver.io.readRowAddr)
  solver.io.readColData := VecInit((0 until gridLength).map { i =>
    matrix(i)(solver.io.readColAddr)
  }).asUInt
  val diagChoices = (0 until gridLength).map { d =>
    d.U -> Cat((0 until gridLength).map { i =>
      matrix(gridLength - 1 - i)(
        (d - 1 - i + gridLength) % gridLength
      )
    })
  }

  solver.io.readDiagData := MuxLookup(
    solver.io.readDiagAddr,
    0.U(gridLength.W)
  )(diagChoices)
}