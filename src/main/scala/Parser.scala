package aoc

import chisel3._
import chisel3.util._

class Parser extends Module {
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(UInt(8.W)))
    val out = Decoupled(UInt(32.W))
    val done = Output(Bool())
  })

  object State extends ChiselEnum {
    val Start, Send, Wait, Stop = Value
  }

  val state = RegInit(State.Start)

  val char = WireDefault(0.U(32.W))
  var value = RegInit(0.U(32.W))

  val isNewline = value === 10.U
  val isEnd = value === "hFF".U(8.W)

  switch(io.in.bits) {
    is('r'.toInt.U(8.W)) {
      char := 0.U
    }
    is('o'.toInt.U(8.W)) {
      char := 1.U
    }
    is('y'.toInt.U(8.W)) {
      char := 2.U
    }
    is('g'.toInt.U(8.W)) {
      char := 3.U
    }
    is('b'.toInt.U(8.W)) {
      char := 4.U
    }
    is('v'.toInt.U(8.W)) {
      char := 5.U
    }
    is("hFF".U) {
      char := "hFF".U
    }
  }

  io.in.ready :=
    ((state === State.Start) || (state === State.Send) || (state === State.Wait)) && io.out.ready

  io.out.valid := ((state === State.Send) || (state === State.Wait)) && !isNewline && !isEnd
  io.done := (state === State.Stop) || isEnd
  io.out.bits := value

  // State transitions
  switch(state) {
    is(State.Start) {
      when(io.in.fire) {
        value := char
        state := State.Send
      }
    }

    is(State.Send) {
      when(io.in.fire) {
        value := char
      }.elsewhen(isEnd) {
        state := State.Stop
      }.otherwise{
        state := State.Wait
      }
    }

    is(State.Wait) {
      when(io.in.fire) {
        value := char
        state := State.Send
      }
    }
  }
}