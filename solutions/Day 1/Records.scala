package aoc

import chisel3._


class CountPair extends Bundle {
  val data = UInt(32.W)
  val count = UInt(8.W)
}

