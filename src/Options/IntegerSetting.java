package Options;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class IntegerSetting extends Setting<Integer> {

    public IntegerSetting(String name, Collection<Integer> possibleValues, int value) {
        super(name, Integer.class, possibleValues, value);
        this.possibleValues = possibleValues;
    }

    public static IntegerSetting createOfRange(String name, int min, int max) {
        List<Integer> range = IntStream.rangeClosed(min, max)
                .boxed()
                .collect(Collectors.toList());
        return new IntegerSetting(name, range, (min+max)/2);
    }

    public IntegerSetting setDefaultValue(Integer value) {
        this.value = value;
        return this;
    }

    public int getMin() {
        return getPossibleValues().stream().findFirst().orElse(0);
    }
    public int getMax() {
        return getPossibleValues().stream().toList().getLast();
    }

    public static IntegerSetting createOfRangeAndInterval(String name, int min, int max, int interval) {
        List<Integer> range = new ArrayList<>();
        for (int i = min; i <= max; i += interval) {
            range.add(i);
        }
        return new IntegerSetting(name, range, min);

    }
}
