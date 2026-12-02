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

  val a, b, c = WireDefault(0.U(32.W))

  val ab = RegNext(a*b, 0.U(64.W))
  io.out.bits := ab * c

  val output_valid = WireDefault(false.B)
  io.out.valid := RegNext(output_valid)

  // [EDIT] Maximum number in input (8.W means maximum answer can be 255, else it overflows)
  val count_mem = SyncReadMem(maxNumber, UInt(8.W))
  loadMemoryFromFileInline(count_mem, "inputs/count_zero.hex")

  // Top 3 registers {number,count} | 0-index is smallest
  val top3 = RegInit(VecInit(Seq.fill(3)((-1).S(40.W).asTypeOf(new CountPair))))

  val value = RegInit(0.U(32.W))
  val newCount = WireDefault(0.U(8.W))

  object State extends ChiselEnum {
    val Start, ReadCount, WriteCount, Wait, Scan, Output = Value
  }

  val state = RegInit(State.Start)
  val scanAddress = RegInit(0.U(32.W))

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
      scanAddress := scanAddress + 1.U

      when(readValid) {
        when(count <= top3(0).count) {
          top3(0).data := scanValue
          top3(0).count := count
          top3(1) := top3(0)
          top3(2) := top3(1)
        }.elsewhen(count <= top3(1).count) {
          top3(1).data := scanValue
          top3(1).count := count
          top3(2) := top3(1)
        }.elsewhen(count <= top3(2).count) {
          top3(2).data := scanValue
          top3(2).count := count
        }
      }

      when(scanAddress === maxNumber.U) {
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