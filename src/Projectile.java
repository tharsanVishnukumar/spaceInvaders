import com.jogamp.opengl.GL2;

public class Projectile extends Entity3D {
    boolean isPlayerShot;
    private static final float PROJECTILE_SPEED = 0.5f;

    Projectile(float x, float y, float z, boolean isPlayerShot) {
        super(x, y, z, 0.2f);
        this.isPlayerShot = isPlayerShot;
    }

    public void move() {
        y += isPlayerShot ? PROJECTILE_SPEED : -PROJECTILE_SPEED;
    }

    public boolean isOffscreen() {
        return y > 15 || y < -15;
    }

    @Override
    void render(GL2 gl) {
        gl.glPushMatrix();
        gl.glTranslatef(x, y, z);
        gl.glScalef(0.2f, 1.0f, 0.2f); // Elongated shape

        if (isPlayerShot) {
            gl.glColor3f(1.0f, 1.0f, 0.0f); // Yellow player shot
        } else {
            gl.glColor3f(1.0f, 0.0f, 0.0f); // Red alien shot
        }
        
        drawCube(gl, size);
        gl.glPopMatrix();
    }
}
