package world.wldgen.structure;

import java.util.ArrayList;
import java.util.List;

public enum ConnectionType {
    F_3WIDE(Fortress.class),
    RF_3WIDE(RedFortress.class),
    RF_2WIDE(RedFortress.class);
    final Class<? extends CompoundStructure> structure;

    ConnectionType(Class<? extends CompoundStructure> structure) {
        this.structure = structure;
    }

    public Class<? extends CompoundStructure> getStructureClass() {
        return structure;
    }

    public static List<ConnectionType> getConnectionsOfClass(Class<? extends CompoundStructure> clazz) {
        List<ConnectionType> connections = new ArrayList<>();
        for (ConnectionType type : ConnectionType.values()) {
            if (type.structure == clazz) connections.add(type);
        }
        return connections;
    }

}
