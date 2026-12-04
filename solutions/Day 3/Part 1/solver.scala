package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class Solver(gridLength: Int = 5) extends Module {
  val io = IO(new Bundle {
    val in_done = Input(Bool())
    val readRowData = Input(UInt(gridLength.W))
    val readRowAddr = Output(UInt(log2Ceil(gridLength).W))
    val readColData = Input(UInt(gridLength.W))
    val readColAddr = Output(UInt(log2Ceil(gridLength).W))
    val readDiagData = Input(UInt(gridLength.W))
    val readDiagAddr = Output(UInt(log2Ceil(gridLength).W)) 
    val done = Output(Bool())
    val out = Output(UInt(128.W))
  })

  object State extends ChiselEnum {
    val Start, Solve, Output = Value
  }
  val state = RegInit(State.Start)
  
  val rowIdx = RegInit(0.U(log2Ceil(gridLength).W))
  val colIdx = RegInit(0.U(log2Ceil(gridLength).W))
  val diagIdx = RegInit(0.U(log2Ceil(gridLength).W))
  val validIdx = RegInit(false.B)

  val row = RegInit(0.U(gridLength.W))
  val col = RegInit(0.U(gridLength.W))
  val diag = RegInit(0.U(gridLength.W))
  val prevRowIdx = RegNext(rowIdx)
  val prevColIdx = RegNext(colIdx)
  val validLines = RegNext(validIdx)

  val squaresFound = RegInit(0.U(gridLength.W))
  val validFound = RegNext(validLines)

  val sum = RegInit(0.U(32.W))

  val sRow = row >> prevColIdx
  val sCol = col >> prevRowIdx
  val sDiag = WireDefault(0.U(gridLength.W))
  sDiag := Mux(prevColIdx >= prevRowIdx,
    (diag & (Fill(gridLength, 1.U(1.W)) >> (prevColIdx - prevRowIdx))) >> prevRowIdx,
    diag >> prevRowIdx
  )

  io.readRowAddr := Mux(validIdx, rowIdx, 0.U)
  io.readColAddr := Mux(validIdx, colIdx, 0.U)
  io.readDiagAddr := Mux(validIdx, diagIdx, 0.U)
  io.out := sum
  io.done := state === State.Output

  // State transitions
  switch(state) {
    is(State.Start) {
      when(io.in_done) {
        state := State.Solve
        validIdx := true.B 
      }
    }

    is(State.Solve) {
      when(validIdx) {
        row := io.readRowData
        col := io.readColData
        diag := io.readDiagData

        colIdx  := Mux(colIdx === (gridLength - 2).U, 0.U, colIdx + 1.U)
        rowIdx  := rowIdx + (colIdx === (gridLength - 2).U).asUInt
        diagIdx := Mux(diagIdx === (gridLength - 1).U, 0.U, diagIdx + 1.U)
      }

      when(validLines) {
        squaresFound := sRow & sCol & sDiag
      }

      when(validFound) {
        sum := sum + Mux(squaresFound(0), PopCount(squaresFound(gridLength - 1, 1)), 0.U)
      }

      when((rowIdx === (gridLength - 2).U) && (colIdx === (gridLength - 2).U)) {
        validIdx := false.B
      }

      when(!validIdx && !validLines && !validFound) {
        state := State.Output
      }
    }
  }
}