package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class Solver extends Module {
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(UInt(32.W)))
    val done = Input(Bool())
    val out = Decoupled(UInt(128.W))
  })

  val a, b, c = WireDefault(0.U(32.W))

  val ab = RegNext(a*b, 0.U(64.W))
  io.out.bits := ab * c

  val output_valid = WireDefault(false.B)
  io.out.valid := RegNext(output_valid)

  // [EDIT] Maximum number in input (8.W means maximum answer can be 255, else it overflows)
  val count_mem = SyncReadMem(1000, UInt(8.W))
  loadMemoryFromFileInline(count_mem, "inputs/count_zero.hex")

  // Top 3 registers {number,count} | 0-index is largest
  val top3 = RegInit(VecInit(Seq.fill(3)(0.U.asTypeOf(new CountPair))))

  val value = RegInit(0.U(32.W))
  val newCount = RegInit(0.U(8.W))

  object State extends ChiselEnum {
    val Start, ReadCount, WriteCount, Compare, Wait, Output = Value
  }

  val state = RegInit(State.Start)

  io.in.ready :=
    (state === State.Start) || (state === State.Compare) || (state === State.Wait)


  val readEnable = WireDefault(false.B)
  val count = count_mem.read(
    value,
    readEnable
  )

  val writeEnable = WireDefault(false.B)
  when(writeEnable) {
    count_mem.write(value, count + 1.U)
  }

  // State transitions
  switch(state) {
    is(State.Start) {
      when(io.in.fire) {
        value := io.in.bits
        state := State.ReadCount
      }
    }

    is(State.ReadCount) {
      readEnable := true.B
      state := State.WriteCount
    }

    is(State.WriteCount) {
      newCount := count + 1.U;
      writeEnable := true.B
      state := State.Compare
    }

    is(State.Compare) {
      when(newCount > top3(0).count) {
        top3(0).count := newCount
        top3(0).data  := value
        when(value === top3(1).data) {
          top3(1) := top3(0)
        }
        when(value === top3(2).data) {
          top3(2) := top3(0)
        }
      }.elsewhen(newCount > top3(1).count) {
        top3(1).count := newCount
        top3(1).data  := value
        when(value === top3(2).data) {
          top3(2) := top3(1)
        }
      }.elsewhen(newCount > top3(2).count) {
        top3(2).count := newCount
        top3(2).data  := value
      }

      when(io.in.fire && !io.done) {
        value := io.in.bits
        state := State.ReadCount
      }.elsewhen(io.done) {
        state := State.Output
      }.otherwise{
        state := State.Wait
      }
    }

    is(State.Wait) {
      when(io.in.fire && !io.done) {
        value := io.in.bits
        state := State.ReadCount
      }.elsewhen(io.done) {
        state := State.Output
      }
    }

    is(State.Output) {
      a := top3(0).data
      b := top3(1).data
      c := top3(2).data
      output_valid := true.B
    }
  }



}