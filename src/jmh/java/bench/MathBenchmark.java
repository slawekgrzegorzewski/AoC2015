package bench;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;

/**
 * Place in src/jmh/java/bench/MathBenchmark.java in a JMH-enabled project.
 * Results are average nanoseconds per benchmark invocation (lower is better).
 * <p>
 * Inputs are non-final state fields to prevent constant folding. Returned
 * results are consumed by JMH. Do not add a loop, random generation, logging,
 * or timing calls inside the benchmark methods.
 * <p>
 * The baseline is a reference for harness/input-access overhead. Do not
 * automatically subtract it: JIT optimizations can differ between methods.
 * These benchmarks measure repeated independent operations, not the latency
 * of a chain in which every operation depends on the previous result.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
@Threads(1)
public class MathBenchmark {

    // Positive finite inputs keep logarithms valid and pow() finite.
    @Param({"123.456", "987654.321"})
    public double x;

    // A non-zero, non-integer operand also serves as the exponent for pow().
    @Param({"3.14159"})
    public double y;

    @Benchmark
    public double baseline() {
        return x;
    }

    @Benchmark
    public double addition() {
        return x + y;
    }

    @Benchmark
    public double subtraction() {
        return x - y;
    }

    @Benchmark
    public double multiplication() {
        return x * y;
    }

    @Benchmark
    public double division() {
        return x / y;
    }

    @Benchmark
    public double power() {
        return Math.pow(x, y);
    }

    @Benchmark
    public double naturalLogarithm() {
        return Math.log(x);
    }

    @Benchmark
    public double decimalLogarithm() {
        return Math.log10(x);
    }
}
