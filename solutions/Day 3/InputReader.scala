
package aoc

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFileInline

class InputReader(inputWidth: Int = 40) extends Module {
  require(inputWidth >= 8 && inputWidth % 8 == 0)

  val io = IO(new Bundle {
    val out = Decoupled(UInt(inputWidth.W))
    val done = Output(Bool())
  })

  val depth = 142

  val memory = SyncReadMem(depth, UInt(inputWidth.W))
  loadMemoryFromFileInline(memory, "inputs/input.hex")

  val nextAddress =
    RegInit(0.U(log2Ceil(depth + 1).W))

  val finishedFetching = RegInit(false.B)
  val doneReg = RegInit(false.B)

  io.done := doneReg

  val buffer = Module(new Queue(
    UInt(inputWidth.W),
    entries = 3,
    pipe = false,
    flow = false
  ))

  io.out <> buffer.io.deq

  val issueRead = Wire(Bool())

  val memoryData = memory.read(nextAddress, issueRead)

  // Response from previous cycle's read request.
  val responseValid = RegNext(issueRead, false.B)

  // Detect FF in any byte of the returned word.
  val byteAnds = VecInit((0 until (inputWidth / 8)).map { i =>
    memoryData(8*i + 7, 8*i).andR
  })

  val markerReturning =
    responseValid && byteAnds.asUInt.orR

  // IMPORTANT: Always enqueue the returning word,
  // including the word containing FF.
  buffer.io.enq.valid := responseValid
  buffer.io.enq.bits := memoryData

  // Reserve space for outstanding memory responses.
  val reserved = buffer.io.count +& responseValid.asUInt
  val roomForRead = reserved < 3.U

  issueRead :=
    !reset.asBool &&
    !finishedFetching &&
    !markerReturning &&
    (nextAddress < depth.U) &&
    roomForRead

  when(issueRead) {
    nextAddress := nextAddress + 1.U
  }

  // Stop fetching immediately after detecting FF.
  when(markerReturning) {
    finishedFetching := true.B
  }

  // Detect FF in the packet currently being output.
  val outputByteAnds = VecInit((0 until (inputWidth / 8)).map { i =>
    io.out.bits(8*i + 7, 8*i).andR
  })

  val outputHasFF = outputByteAnds.asUInt.orR

  // Assert done one clock cycle after the FF packet
  // successfully transfers to the downstream module.
  when(io.out.fire && outputHasFF) {
    doneReg := true.B
  }

  when(responseValid) {
    assert(buffer.io.enq.ready)
  }
}
