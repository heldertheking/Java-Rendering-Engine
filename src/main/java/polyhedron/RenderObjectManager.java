package polyhedron;

import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class RenderObjectManager {
    @Getter
    private static final RenderObjectManager instance = new RenderObjectManager();
    private static final HashMap<UUID, Polyhedron> renderObjects = new HashMap<>();

    // Basic CRUD operations
    public UUID addRenderObject(Polyhedron polyhedron) {
        UUID id = UUID.randomUUID();
        renderObjects.put(id, polyhedron);
        return id;
    }

    public Polyhedron getRenderObject(UUID id) {
        return renderObjects.get(id);
    }

    public List<Polyhedron> getAllRenderObjects() {
        return List.copyOf(renderObjects.values());
    }

    public Polyhedron removeRenderObject(UUID id) {
        return renderObjects.remove(id);
    }

    public void clear() {
        renderObjects.clear();
    }
}
