package particle;

import java.util.ArrayList;
import java.util.List;

public class ParticleGroups {

    static List<ParticleGroup> groups = new ArrayList<>();




    public static <P extends ParticleGroup> P register(P group) {
        groups.add(group);
        return group;
    }


}
