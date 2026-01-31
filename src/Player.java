import com.jogamp.opengl.GL2;

public class Player extends Entity3D {
    final int maxHealth = 3;
    int health;
    long lastHitTime = 0;
    final long invincibilityDuration = 2000; // 2 seconds

    Player(float x, float y, float z) {
        super(x, y, z, 1.0f);
        this.health = maxHealth;
    }

    public void takeHit() {
        if (!isInvincible()) {
            this.health--;
            this.lastHitTime = System.currentTimeMillis();
        }
    }

    public boolean isInvincible() {
        return System.currentTimeMillis() < lastHitTime + invincibilityDuration;
    }

    @Override
    void render(GL2 gl) {
        // Blink effect when invincible
        if (isInvincible() && (System.currentTimeMillis() / 100) % 2 == 0) {
            return;
        }

        gl.glPushMatrix();
        gl.glTranslatef(x, y, z);
        gl.glColor3f(0.2f, 1.0f, 0.2f); // Green player

        // Body
        gl.glPushMatrix();
        gl.glScalef(1.0f, 0.5f, 1.0f);
        drawCube(gl, 0.8f);
        gl.glPopMatrix();

        // Cockpit
        gl.glPushMatrix();
        gl.glTranslatef(0, 0.5f, 0);
        gl.glScalef(0.4f, 0.4f, 0.6f);
        gl.glColor3f(0.8f, 0.8f, 1.0f);
        drawCube(gl, 1.0f);
        gl.glPopMatrix();

        // Cannon
        gl.glPushMatrix();
        gl.glTranslatef(0, 0, 0.5f);
        gl.glScalef(0.1f, 0.1f, 0.5f);
        gl.glColor3f(1.0f, 1.0f, 1.0f);
        drawCube(gl, 1.0f);
        gl.glPopMatrix();

        gl.glPopMatrix();
    }
}
