import com.jogamp.opengl.GL2;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Bunker {
    private final List<CubeBunker> cubes = new ArrayList<>();

    Bunker(float startX, float startY, float startZ) {
        // Create a 5x4 grid of cubes for the bunker, with an arch
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                // Carve out the arch in the middle
                if (row < 2 && (col > 0 && col < 4)) {
                    continue;
                }
                cubes.add(new CubeBunker(startX + col * 0.5f, startY - row * 0.5f, startZ));
            }
        }
    }
    
    /**
     * Checks if a projectile hits any part of the bunker.
     * If a hit occurs, the hit cube is removed and returned.
     * @param p The projectile to check against.
     * @return The CubeBunker that was hit, or null if no collision.
     */
    public CubeBunker checkCollision(Projectile p) {
        for (Iterator<CubeBunker> it = cubes.iterator(); it.hasNext(); ) {
            CubeBunker cube = it.next();
            if (p.isCollidingWith(cube)) {
                it.remove();
                return cube; // Return the specific cube that was hit
            }
        }
        return null; // No hit
    }

    public void render(GL2 gl) {
        for (CubeBunker cube : cubes) {
            cube.render(gl);
        }
    }
}
