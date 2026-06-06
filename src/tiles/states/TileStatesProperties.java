package tiles.states;

import entity.EntityType;
import tiles.states.property_enums.*;

import java.util.HashMap;
import java.util.Map;

public class TileStatesProperties {

    public static Map<String, Object> PROPERTIES = new HashMap<>();

    public static EnumProperty<FacingDir> FACING = create("facing_dir", FacingDir.class);
    public static BooleanProperty OPEN = create("open");
    public static EnumProperty<Hinge> HINGE = create("hinge", Hinge.class);
    public static EnumProperty<FluidsNeighbors> NORTH = create("north", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> EAST = create("east", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> SOUTH = create("south", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> WEST = create("west", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> NORTH_EAST = create("north_east", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> NORTH_WEST = create("north_west", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> SOUTH_EAST = create("south_east", FluidsNeighbors.class);
    public static EnumProperty<FluidsNeighbors> SOUTH_WEST = create("south_west", FluidsNeighbors.class);
    public static BooleanProperty ACTIVE = create("active");
    public static EnumProperty<ChestType> CHEST_TYPE = create("chest_type", ChestType.class);
    public static EnumProperty<TreeTypes> TREE_TYPE = create("tree_type", TreeTypes.class);




    public static EnumProperty<EntityType> ENTITY_TYPE = create("entity_type", EntityType.class);

    public static BooleanProperty create(String name) {
        BooleanProperty prop = BooleanProperty.create(name);
        PROPERTIES.put(name, prop);
        return prop;
    }

    public static <T extends Enum<T>> EnumProperty<T> create(String name, Class<T> clazz) {
        EnumProperty<T> prop = EnumProperty.create(name, clazz);
        PROPERTIES.put(name, prop);
        return prop;
    }

    public static Property<?> getPropByNameId(String nameId) {
        return (Property<?>) PROPERTIES.get(nameId);
    }
}
