import com.jogamp.opengl.GL2;

public class Alien extends Entity3D {
    
    public enum AlienType { SQUID, CRAB, OCTOPUS }
    AlienType type;

    Alien(float x, float y, float z, AlienType type) {
        super(x, y, z, 0.8f);
        this.type = type;
    }
    
    public int getPoints() {
        switch(type) {
            case SQUID: return 30;
            case CRAB: return 20;
            case OCTOPUS: return 10;
            default: return 0;
        }
    }

    @Override
    void render(GL2 gl) {
        gl.glPushMatrix();
        gl.glTranslatef(x, y, z);
        switch(type) {
            case SQUID: renderSquid(gl); break;
            case CRAB: renderCrab(gl); break;
            case OCTOPUS: renderOctopus(gl); break;
        }
        gl.glPopMatrix();
    }

    private void renderSquid(GL2 gl) {
        gl.glColor3f(0.6f, 1.0f, 0.6f); // Light Green
        float s = 0.2f; // Voxel size
        drawCube(gl, s, 0, s, 0);
        drawCube(gl, s, -s*2, 0, 0);
        drawCube(gl, s, 0, 0, 0);
        drawCube(gl, s, s*2, 0, 0);
        drawCube(gl, s, -s, -s, 0);
        drawCube(gl, s, s, -s, 0);
        drawCube(gl, s, 0, -s*2, 0);
    }

    private void renderCrab(GL2 gl) {
        gl.glColor3f(1.0f, 0.6f, 0.6f); // Light Red
        float s = 0.2f; // Voxel size
        drawCube(gl, s, -s, s, 0);
        drawCube(gl, s, s, s, 0);
        drawCube(gl, s, -s*2, 0, 0);
        drawCube(gl, s, -s, 0, 0);
        drawCube(gl, s, 0, 0, 0);
        drawCube(gl, s, s, 0, 0);
        drawCube(gl, s, s*2, 0, 0);
        drawCube(gl, s, -s*2, -s, 0);
        drawCube(gl, s, -s, -s, 0);
        drawCube(gl, s, s, -s, 0);
        drawCube(gl, s, s*2, -s, 0);
    }
    
    private void renderOctopus(GL2 gl) {
        gl.glColor3f(0.7f, 0.7f, 1.0f); // Light Blue
        float s = 0.2f; // Voxel size
        drawCube(gl, s, 0, s, 0);
        drawCube(gl, s, -s, 0, 0);
        drawCube(gl, s, s, 0, 0);
        drawCube(gl, s, -s*2, -s, 0);
        drawCube(gl, s, s*2, -s, 0);
        drawCube(gl, s, -s, -s*2, 0);
        drawCube(gl, s, s, -s*2, 0);
    }
}
