package riscv

import chisel3._
import chisel3.util._

/** The branch comparator: whether a branch is taken, from its funct3 (`beq` 0, `bne` 1, `blt` 4,
  * `bge` 5, `bltu` 6, `bgeu` 7) and its two registers. `lt` and `ge` compare as signed numbers,
  * `ltu` and `geu` as unsigned ones.
  */
class BranchUnit extends Module {
  val io = IO(new Bundle {
    val funct3 = Input(UInt(3.W))
    val a      = Input(UInt(32.W))
    val b      = Input(UInt(32.W))
    val taken  = Output(Bool())
  })

  val eq  = io.a === io.b              // beq / bne
  val lt  = io.a.asSInt < io.b.asSInt  // blt / bge  (signed)
  val ltu = io.a < io.b                // bltu / bgeu (unsigned)

  val t = WireDefault(false.B)
  switch(io.funct3) {
    is(0.U) { t := eq   } // beq
    is(1.U) { t := !eq  } // bne
    is(4.U) { t := lt   } // blt
    is(5.U) { t := !lt  } // bge
    is(6.U) { t := ltu  } // bltu
    is(7.U) { t := !ltu } // bgeu
  }
  io.taken := t
}
