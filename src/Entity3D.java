import com.jogamp.opengl.GL2;
import java.awt.Rectangle;

public abstract class Entity3D {
    float x, y, z, size;

    Entity3D(float x, float y, float z, float size) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.size = size;
    }

    abstract void render(GL2 gl);

    public boolean isCollidingWith(Entity3D other) {
        float this_x_min = this.x - this.size;
        float this_x_max = this.x + this.size;
        float this_y_min = this.y - this.size;
        float this_y_max = this.y + this.size;

        float other_x_min = other.x - other.size;
        float other_x_max = other.x + other.size;
        float other_y_min = other.y - other.size;
        float other_y_max = other.y + other.size;

        return this_x_max > other_x_min &&
               this_x_min < other_x_max &&
               this_y_max > other_y_min &&
               this_y_min < other_y_max;
    }

    // Static helper methods for drawing, accessible by all subclasses
    protected static void drawCube(GL2 gl, float size) {
        drawCube(gl, size, 0, 0, 0);
    }

    protected static void drawCube(GL2 gl, float size, float offsetX, float offsetY, float offsetZ) {
        gl.glPushMatrix();
        gl.glTranslatef(offsetX, offsetY, offsetZ);
        gl.glBegin(GL2.GL_QUADS);
        // Front Face
        gl.glNormal3f(0.0f, 0.0f, 1.0f);
        gl.glVertex3f(-size, -size, size);
        gl.glVertex3f(size, -size, size);
        gl.glVertex3f(size, size, size);
        gl.glVertex3f(-size, size, size);
        // Back Face
        gl.glNormal3f(0.0f, 0.0f, -1.0f);
        gl.glVertex3f(-size, -size, -size);
        gl.glVertex3f(-size, size, -size);
        gl.glVertex3f(size, size, -size);
        gl.glVertex3f(size, -size, -size);
        // Top Face
        gl.glNormal3f(0.0f, 1.0f, 0.0f);
        gl.glVertex3f(-size, size, -size);
        gl.glVertex3f(-size, size, size);
        gl.glVertex3f(size, size, size);
        gl.glVertex3f(size, size, -size);
        // Bottom Face
        gl.glNormal3f(0.0f, -1.0f, 0.0f);
        gl.glVertex3f(-size, -size, -size);
        gl.glVertex3f(size, -size, -size);
        gl.glVertex3f(size, -size, size);
        gl.glVertex3f(-size, -size, size);
        // Right face
        gl.glNormal3f(1.0f, 0.0f, 0.0f);
        gl.glVertex3f(size, -size, -size);
        gl.glVertex3f(size, size, -size);
        gl.glVertex3f(size, size, size);
        gl.glVertex3f(size, -size, size);
        // Left Face
        gl.glNormal3f(-1.0f, 0.0f, 0.0f);
        gl.glVertex3f(-size, -size, -size);
        gl.glVertex3f(-size, -size, size);
        gl.glVertex3f(-size, size, size);
        gl.glVertex3f(-size, size, -size);
        gl.glEnd();
        gl.glPopMatrix();
    }
}
