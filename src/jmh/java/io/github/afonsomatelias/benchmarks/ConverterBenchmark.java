package io.github.afonsomatelias.benchmarks;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import io.github.afonsomatelias.Configurations.ConverterConfiguration;
import io.github.afonsomatelias.IConverter;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
@State(Scope.Benchmark)
public class ConverterBenchmark {

    private IConverter converter;
    private BenchmarkSource source;
    private List<BenchmarkSource> sources;

    @Param({"100", "1000", "10000"})
    public int listSize;

    @Setup
    public void setup() {
        ConverterConfiguration configuration = new ConverterConfiguration();
        configuration.setSilentLogs(true);
        configuration.addTransform(String.class, String[].class, (sourceValue) ->
            sourceValue.split(";")
        );
        converter = configuration.createConverter();

        source = new BenchmarkSource(
            "Benchmark product",
            19.95f,
            42,
            "Liquid;Refrigerator"
        );

        sources = new ArrayList<BenchmarkSource>(listSize);
        for (int i = 0; i < listSize; i++) {
            sources.add(new BenchmarkSource(
                "Product " + i,
                i + 0.5f,
                i,
                "Category " + i
            ));
        }
    }

    @Benchmark
    public BenchmarkDestination mapObject() {
        return converter.map(source).to(BenchmarkDestination.class);
    }

    @Benchmark
    public BenchmarkSource copyObject() {
        return converter.map(source).to();
    }

    @Benchmark
    public List<BenchmarkDestination> mapList() {
        return converter.map(sources).to(BenchmarkDestination.class);
    }

    public static class BenchmarkSource {
        private String name;
        private Float price;
        private Integer quantity;
        private String categories;

        public BenchmarkSource() {
        }

        public BenchmarkSource(String name, Float price, Integer quantity, String categories) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
            this.categories = categories;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Float getPrice() {
            return price;
        }

        public void setPrice(Float price) {
            this.price = price;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getCategories() {
            return categories;
        }

        public void setCategories(String categories) {
            this.categories = categories;
        }
    }

    public static class BenchmarkDestination {
        private String name;
        private Float price;
        private Integer quantity;
        private String[] categories;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Float getPrice() {
            return price;
        }

        public void setPrice(Float price) {
            this.price = price;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String[] getCategories() {
            return categories;
        }

        public void setCategories(String[] categories) {
            this.categories = categories;
        }
    }
}
