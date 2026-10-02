package world;

import java.util.Objects;

public enum WLDType {
    NORMAL("n"),
    FINAL("f");

    public final String name;

    WLDType(String name) {
        this.name = name;
    }

    public static WLDType getType(String name) {
        for (WLDType t : WLDType.values()) {
            if (Objects.equals(t.name, name)) return t;
        }
        return null;
    }
}
