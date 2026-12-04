package aoc

import chisel3._
import chisel3.util._

class Parser(gridLength: Int = 5) extends Module {
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(UInt((gridLength * 8).W)))
    val in_done = Input(Bool())
    val writeData = Output(UInt(gridLength.W))
    val writeRowAddr = Output(UInt(log2Ceil(gridLength).W))
    val writeEnable = Output(Bool())
    val done = Output(Bool())
  })

  object State extends ChiselEnum {
    val Start, Store, Done = Value
  }
  val state = RegInit(State.Start)

  val value = RegInit(0.U((gridLength * 8).W))
  val rowIdx = RegInit(0.U(log2Ceil(gridLength).W))

  val valueBits = VecInit((0 until gridLength).reverse.map { i =>
    value(8*i + 7, 8*i) === "h23".U
  }).asUInt

  io.writeData := valueBits
  io.writeRowAddr := rowIdx
  io.writeEnable := false.B
  io.in.ready := (state === State.Start) || (state === State.Store)
  io.done := state === State.Done

  switch(state) {
    is(State.Start) {
      when(io.in.fire) {
        value := io.in.bits
        state := State.Store
      }
    }

    is(State.Store) {
      when(io.in.fire) {
        io.writeEnable := true.B
        rowIdx := rowIdx + 1.U
        value := io.in.bits
      }.elsewhen(io.in_done) {
        state := State.Done
      }.otherwise {
        io.writeEnable := true.B
        rowIdx := rowIdx + 1.U
        state := State.Start
      }
    }
  }
}