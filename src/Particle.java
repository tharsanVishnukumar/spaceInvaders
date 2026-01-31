import com.jogamp.opengl.GL2;
import java.util.Random;

public class Particle extends Entity3D {
    private float velX, velY, velZ;
    private int lifetime;
    private final float r, g, b;

    Particle(float x, float y, float z, float r, float g, float b) {
        super(x, y, z, 0.1f);
        this.r = r;
        this.g = g;
        this.b = b;
        
        Random rand = new Random();
        velX = (rand.nextFloat() - 0.5f) * 0.3f;
        velY = (rand.nextFloat() - 0.5f) * 0.3f;
        velZ = (rand.nextFloat() - 0.5f) * 0.3f;
        lifetime = 50 + rand.nextInt(50); // frames
    }

    public void update() {
        x += velX;
        y += velY;
        z += velZ;
        lifetime--;
    }

    public boolean isDead() {
        return lifetime <= 0;
    }

    @Override
    void render(GL2 gl) {
        gl.glPushMatrix();
        gl.glTranslatef(x, y, z);
        gl.glColor3f(r, g, b);
        // Particle size shrinks over its lifetime
        drawCube(gl, size * (lifetime / 100.0f));
        gl.glPopMatrix();
    }
}
