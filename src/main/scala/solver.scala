package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class Solver(maxNumber: Int = 6) extends Module {
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(UInt(32.W)))
    val done = Input(Bool())
    val out = Decoupled(UInt(128.W))
  })

  

  // [EDIT] Maximum number in input (16.W means maximum frequency can be 65535, else it overflows)
  val count_mem = SyncReadMem(maxNumber, UInt(16.W))
  loadMemoryFromFileInline(count_mem, "inputs/count_zero.hex")

  val value = RegInit(0.U(32.W))
  val newCount = WireDefault(0.U(16.W))

  object State extends ChiselEnum {
    val Start, ReadCount, WriteCount, Wait, Scan, Output = Value
  }

  val state = RegInit(State.Start)
  val scanAddress = RegInit(1.U(32.W))

  io.in.ready :=
    (state === State.Start) || (state === State.WriteCount) || (state === State.Wait)


  val readAddress = WireDefault(0.U(32.W))
  val readEnable = WireDefault(false.B)
  val count = count_mem.read(
    readAddress,
    readEnable
  )
  val scanValue = RegNext(scanAddress, 0.U(32.W))
  val readValid = RegNext(readEnable, false.B);

  val writeEnable = WireDefault(false.B)
  when(writeEnable) {
    count_mem.write(value, newCount)
  }

  val sum = RegInit(0.U(32.W))

  val seenNonzero = RegInit(false.B)
  val toSubtract = seenNonzero || count.orR

  io.out.bits := sum
  io.out.valid := state === State.Output

  // State transitions
  switch(state) {
    is(State.Start) {
      when(io.in.fire) {
        value := io.in.bits
        state := State.ReadCount
      }
    }

    is(State.ReadCount) {
      readAddress := value
      readEnable := true.B
      state := State.WriteCount
    }

    is(State.WriteCount) {
      newCount := count + 1.U;
      writeEnable := true.B
      when(io.in.fire && !io.done) {
        value := io.in.bits
        state := State.ReadCount
      }.elsewhen(io.done) {
        state := State.Scan
      }.otherwise{
        state := State.Wait
      }
    }

    is(State.Wait) {
      when(io.in.fire && !io.done) {
        value := io.in.bits
        state := State.ReadCount
      }.elsewhen(io.done) {
        state := State.Scan
      }
    }

    is(State.Scan) {
      readAddress := scanAddress
      readEnable := true.B
      scanAddress := Mux(scanAddress === (maxNumber - 1).U, 0.U, scanAddress + 1.U)
      

      when(readValid) {
        sum := sum + Mux(count.orR, (count << 2)  + (count << 1), 0.U) - Mux(toSubtract, scanValue.orR, 0.U)
        seenNonzero := toSubtract
      }

      when(readValid && (scanAddress === 1.U)) {
        state := State.Output
      }
    }
  }



}