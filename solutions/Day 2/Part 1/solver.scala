package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class Solver(maxNumber: Int = 1000) extends Module {
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(UInt(32.W)))
    val done = Input(Bool())
    val out = Decoupled(UInt(128.W))
  })

  val sum = RegInit(0.U(32.W))

  io.out.bits := sum

  val value = RegInit(0.U(32.W))
  val prevValue = RegInit(0.U(32.W)) // start at waypoint 'r'
  val incr = Mux(value <= prevValue, value + 6.U - prevValue, value - prevValue)

  object State extends ChiselEnum {
    val Start, Process, Output = Value
  }
  val state = RegInit(State.Start)

  io.in.ready :=
    (state === State.Start) || (state === State.Process)

  io.out.valid := state === State.Output

  // State transitions
  switch(state) {
    is(State.Start) {
      when(io.in.fire) {
        value := io.in.bits
        state := State.Process
      }
    }

    is(State.Process) {
      sum := sum + incr
      prevValue := value
      when(io.in.fire) {
        value := io.in.bits
      }.elsewhen(io.done) {
        state := State.Output
      }
    }

    is(State.Output) {
      io.out.valid := true.B
    }
  }



}