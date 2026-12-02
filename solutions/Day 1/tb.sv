`timescale 1ns/1ps

module tb;

  logic clock = 0;
  logic reset = 1;

  logic ready = 1;
  wire valid;
  wire [127:0] result;

  Top dut (
    .clock(clock),
    .reset(reset),
    .io_out_ready(ready),
    .io_out_valid(valid),
    .io_out_bits(result)
  );

  // Toggle every 5 ns: one complete clock cycle is 10 ns.
  always #5 clock = ~clock;

  // Release reset away from the rising sampling edge.
  initial begin
    repeat (3) @(negedge clock);
    reset = 0;
  end

  always @(posedge clock) begin
    if (!reset) begin
      if (valid && ready) begin
        $display("Result = %0d", result);
        $finish;
      end
    end
  end

  // Prevent a broken circuit from running forever.
  initial begin
    #1000000;
    $fatal(1, "Simulation timed out");
  end

endmodule