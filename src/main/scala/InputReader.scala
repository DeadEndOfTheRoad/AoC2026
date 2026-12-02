package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class InputReader extends Module {
  val io = IO(new Bundle {
    val out = Decoupled(UInt(8.W))
  })

  // [EDIT] Write the value that convert.py outputs
  val depth = 1004

  val memory = SyncReadMem(depth, UInt(16.W))
  loadMemoryFromFileInline(memory, "inputs/input.hex")

  // Counts issued reads. Can also represent depth.
  val nextAddress =
    RegInit(0.U(log2Ceil(depth + 1).W))

  val finishedFetching = RegInit(false.B)

  // Three bytes of buffering, with ready/valid interfaces.
  val buffer = Module(new Queue(
    UInt(8.W),
    entries = 3,
    pipe = false,
    flow = false
  ))

  io.out <> buffer.io.deq

  // Declared first; its controlling expression comes below.
  val issueRead = Wire(Bool())

  val memoryData = memory.read(nextAddress, issueRead)

  // A read issued in the previous cycle returns this cycle.
  val responseValid = RegNext(issueRead, false.B)

  buffer.io.enq.valid := responseValid
  buffer.io.enq.bits := memoryData

  // Count stored bytes plus the returning byte's reservation.
  val reserved = buffer.io.count +& responseValid.asUInt
  val roomForRead = reserved < 3.U

  val markerReturning =
    responseValid && (memoryData === "hFF".U(8.W))

  issueRead :=
    !reset.asBool &&
    !finishedFetching &&
    !markerReturning &&
    (nextAddress < depth.U) &&
    roomForRead 

  when(issueRead) {
    nextAddress := nextAddress + 1.U
  }

  when(markerReturning) {
    finishedFetching := true.B
  }

  // Every returning byte must have somewhere to go.
  when(responseValid) {
    assert(buffer.io.enq.ready)
  }
}