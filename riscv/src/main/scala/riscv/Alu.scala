package riscv

import chisel3._
import chisel3.util._

/** The ALU: `out` is `a op b`. Shifts use the low log2(width) bits of `b`; `Slt` and `Sltu` give 1
  * or 0 (signed and unsigned comparison).
  */
class Alu(width: Int = 32) extends Module {
  val io = IO(new Bundle {
    val op  = Input(AluOp())
    val a   = Input(UInt(width.W))
    val b   = Input(UInt(width.W))
    val out = Output(UInt(width.W))
    
  })

  // shift amount: low log2(width) bits of b (5 bits when width = 32)
  val sh = io.b(log2Ceil(width) - 1, 0)

  val res = WireDefault(0.U(width.W))
  switch(io.op) {
    is(AluOp.Add)  { res := io.a + io.b }
    is(AluOp.Sub)  { res := io.a - io.b }
    is(AluOp.And)  { res := io.a & io.b }
    is(AluOp.Or)   { res := io.a | io.b }
    is(AluOp.Xor)  { res := io.a ^ io.b }
    is(AluOp.Sll)  { res := (io.a << sh)(width - 1, 0) } // cut back to width bits
    is(AluOp.Srl)  { res := io.a >> sh }                 // logical: fill with 0
    is(AluOp.Sra)  { res := (io.a.asSInt >> sh).asUInt } // arithmetic: fill with sign bit
    is(AluOp.Slt)  { res := (io.a.asSInt < io.b.asSInt).asUInt }
    is(AluOp.Sltu) { res := (io.a < io.b).asUInt }
  }
  io.out := res

  // Exercise: compute `a op b` for every AluOp
}
