package bench;

import ch.obermuhlner.math.big.BigDecimalMath;
import org.openjdk.jmh.annotations.*;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.concurrent.TimeUnit;

/**
 * Place alongside MathBenchmark in src/jmh/java/bench/.
 * Additional Gradle Kotlin DSL dependency:
 * dependencies { add("jmh", "ch.obermuhlner:big-math:2.3.2") }
 * <p>
 * Uses the same inputs and benchmark names as MathBenchmark. Precision is
 * measured in significant decimal digits, not digits after the decimal point.
 * Sixteen digits are roughly comparable to double's precision, but decimal
 * and binary floating-point arithmetic do not have identical semantics.
 * <p>
 * Setup parses input strings once, outside measurement. Arithmetic benchmarks
 * include result allocation and rounding, but exclude input construction.
 * All results are returned for JMH to consume. No conversion to double is
 * performed in the benchmark methods.
 * <p>
 * BigDecimal has no logarithms and its pow() accepts only integer exponents.
 * General power (x ^ 3.14159) and logarithms therefore use big-math.
 * Results reflect a warmed-up JVM, including the library's constant caches.
 * The baseline returns an existing reference; do not subtract it mechanically.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
@Threads(1)
public class BigDecimalBenchmark {

    @Param({"123.456", "987654.321"})
    public String x;

    @Param({"3.14159"})
    public String y;

    @Param({"16", "34"})
    public int precision;

    private BigDecimal left;
    private BigDecimal right;
    private MathContext mathContext;

    @Setup(Level.Trial)
    public void setup() {
        mathContext = new MathContext(precision, RoundingMode.HALF_EVEN);
        left = new BigDecimal(x);
        right = new BigDecimal(y);
    }

    @Benchmark
    public BigDecimal baseline() {
        return left;
    }

    @Benchmark
    public BigDecimal addition() {
        return left.add(right, mathContext);
    }

    @Benchmark
    public BigDecimal subtraction() {
        return left.subtract(right, mathContext);
    }

    @Benchmark
    public BigDecimal multiplication() {
        return left.multiply(right, mathContext);
    }

    @Benchmark
    public BigDecimal division() {
        return left.divide(right, mathContext);
    }

    @Benchmark
    public BigDecimal power() {
        return BigDecimalMath.pow(left, right, mathContext);
    }

    @Benchmark
    public BigDecimal naturalLogarithm() {
        return BigDecimalMath.log(left, mathContext);
    }

    @Benchmark
    public BigDecimal decimalLogarithm() {
        return BigDecimalMath.log10(left, mathContext);
    }
}
