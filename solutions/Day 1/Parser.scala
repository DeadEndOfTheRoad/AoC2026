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
    val Start, Read, Valid, Stop = Value
  }

  val state = RegInit(State.Start)

  val value = RegInit(0.U(32.W))

  // Remembers whether the pending pair ends the input.
  val finalValue = RegInit(false.B)

  val char = io.in.bits

  val isDigit = (char >= 48.U) && (char <= 57.U)
  val isSpace = char === 32.U
  val isNewline = char === 10.U
  val isCR = char === 13.U
  val isEnd = char === "hFF".U(8.W)

  val digit = char - 48.U

  io.in.ready :=
    (state =/= State.Valid) && (state =/= State.Stop)

  io.out.valid := state === State.Valid
  io.out.bits := value
  io.done := state === State.Stop

  // State transitions
  switch(state) {
    is(State.Start) {
      when(io.in.fire) {
        when(isDigit) {
          value := digit
          state := State.Read
        }.elsewhen(isEnd) {
          state := State.Stop
        }
      }
    }

    is(State.Read) {
      when(io.in.fire) {
        when(isDigit) {
          value := (value << 3) + (value << 1) + digit
        }.elsewhen(isNewline) {
          state := State.Valid
        }.elsewhen(isEnd) {
          state := State.Valid
          finalValue := true.B
        }
      }
    }

    is(State.Valid) {
      when(io.out.fire) {
        when(finalValue) {
          state := State.Stop
        }.otherwise{
          state := State.Start
        }
        value := 0.U
      }
    }
  }

}