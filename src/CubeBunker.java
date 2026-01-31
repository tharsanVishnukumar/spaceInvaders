import com.jogamp.opengl.GL2;

public class CubeBunker extends Entity3D {

    CubeBunker(float x, float y, float z) {
        super(x, y, z, 0.25f);
    }

    @Override
    void render(GL2 gl) {
        gl.glPushMatrix();
        gl.glTranslatef(x, y, z);
        gl.glColor3f(0.3f, 1.0f, 0.3f); // Greenish bunker
        drawCube(gl, size);
        gl.glPopMatrix();
    }
}
