package riscv

import chisel3._
import chisel3.util._

/** Takes the loaded value out of the memory word: `rdata` is the whole word at the (word-aligned)
  * address, `offset` the byte address's low two bits, and `funct3` the load (`lb` 0, `lh` 1, `lw` 2,
  * `lbu` 4, `lhu` 5). The byte or half-word starts at byte `offset` of the word (little-endian), and
  * is sign-extended (`lb`, `lh`) or zero-extended (`lbu`, `lhu`) to 32 bits. The address is aligned:
  * a half-word starts at offset 0 or 2.
  */
class LoadExtend extends Module {
  val io = IO(new Bundle {
    val funct3 = Input(UInt(3.W))
    val offset = Input(UInt(2.W))
    val rdata  = Input(UInt(32.W))
    val value  = Output(UInt(32.W))
  })

  // move the wanted byte/half-word down to bit 0 (offset bytes = offset*8 bits)
  val shifted = io.rdata >> (io.offset << 3)
  val byte = shifted(7, 0)
  val half = shifted(15, 0)

  val out = WireDefault(io.rdata) // lw: the whole word
  switch(io.funct3) {
    is(0.U) { out := Cat(Fill(24, byte(7)), byte) } // lb : copy sign bit
    is(1.U) { out := Cat(Fill(16, half(15)), half) } // lh : copy sign bit
    is(4.U) { out := Cat(0.U(24.W), byte) }          // lbu: fill with 0
    is(5.U) { out := Cat(0.U(16.W), half) }          // lhu: fill with 0
  }
  io.value := out
}
