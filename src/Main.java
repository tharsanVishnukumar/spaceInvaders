import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.glu.GLU;
import com.jogamp.opengl.util.Animator;
import com.jogamp.opengl.util.awt.TextRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Main extends GLCanvas implements GLEventListener, KeyListener {

    // Game constants
    private static final int ALIEN_ROWS = 5;
    private static final int ALIEN_COLS = 11;
    private static final float ALIEN_SPEED_START = 0.05f;
    private static final float PLAYER_SPEED = 0.2f;

    // Game objects
    private Player player;
    private final List<Alien> aliens = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Bunker> bunkers = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    
    // Game state management
    private enum GameState { PLAYING, GAME_OVER }
    private GameState gameState = GameState.PLAYING;
    private int score = 0;
    private TextRenderer textRenderer;

    // Game state variables
    private float alienSpeed = ALIEN_SPEED_START;
    private int alienDirection = 1;
    private long lastAlienMoveTime = 0;
    private long alienMoveInterval = 1000;

    // Input state
    private boolean movingLeft = false;
    private boolean movingRight = false;
    private long lastShotTime = 0;
    private final long shotCooldown = 500;

    public Main() {
        this.addGLEventListener(this);
        this.addKeyListener(this);
        this.setFocusable(true);
    }

    public static void main(String[] args) {
        GLCanvas canvas = new Main();
        canvas.setPreferredSize(new Dimension(1024, 768));
        final JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(canvas);
        frame.setTitle("3D Space Invaders");
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        final Animator animator = new Animator(canvas);
        animator.start();
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glClearColor(0.0f, 0.0f, 0.1f, 0.0f);
        gl.glEnable(GL2.GL_DEPTH_TEST);
        gl.glEnable(GL2.GL_LIGHTING);
        gl.glEnable(GL2.GL_LIGHT0);
        gl.glEnable(GL2.GL_COLOR_MATERIAL);
        gl.glColorMaterial(GL2.GL_FRONT, GL2.GL_AMBIENT_AND_DIFFUSE);

        float[] lightAmbient = {0.3f, 0.3f, 0.3f, 1.0f};
        float[] lightDiffuse = {1.0f, 1.0f, 1.0f, 1.0f};
        float[] lightPosition = {0.0f, 20.0f, 20.0f, 1.0f};
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_AMBIENT, lightAmbient, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_DIFFUSE, lightDiffuse, 0);
        gl.glLightfv(GL2.GL_LIGHT0, GL2.GL_POSITION, lightPosition, 0);
        
        float[] matSpecular = { 0.8f, 0.8f, 0.8f, 1.0f };
        gl.glMaterialfv(GL2.GL_FRONT, GL2.GL_SPECULAR, matSpecular, 0);
        gl.glMaterialf(GL2.GL_FRONT, GL2.GL_SHININESS, 64.0f);

        textRenderer = new TextRenderer(new Font("SansSerif", Font.BOLD, 36));
        initializeGame();
    }
    
    private void initializeGame() {
        gameState = GameState.PLAYING;
        score = 0;
        player = new Player(0, -12, 0);

        aliens.clear();
        for (int row = 0; row < ALIEN_ROWS; row++) {
            Alien.AlienType type;
            if (row == 0) type = Alien.AlienType.SQUID;
            else if (row < 3) type = Alien.AlienType.CRAB;
            else type = Alien.AlienType.OCTOPUS;
            
            for (int col = 0; col < ALIEN_COLS; col++) {
                float x = -10.0f + col * 2.0f;
                float y = 10.0f - row * 1.8f;
                aliens.add(new Alien(x, y, 0, type));
            }
        }
        
        bunkers.clear();
        for(int i = 0; i < 4; i++) bunkers.add(new Bunker(-15.0f + i * 10.0f, -8.0f, 0));

        projectiles.clear();
        particles.clear();
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();
        GLU glu = new GLU();
        height = (height == 0) ? 1 : height;
        float aspect = (float) width / height;
        gl.glViewport(0, 0, width, height);
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glLoadIdentity();
        glu.gluPerspective(45.0, aspect, 1.0, 100.0);
        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glLoadIdentity();
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        update();
        render(drawable);
    }

    private void update() {
        if (gameState != GameState.PLAYING) return;

        if (movingLeft) player.x -= PLAYER_SPEED;
        if (movingRight) player.x += PLAYER_SPEED;
        if (player.x < -22) player.x = -22;
        if (player.x > 22) player.x = 22;

        for (Iterator<Projectile> it = projectiles.iterator(); it.hasNext(); ) {
            Projectile p = it.next();
            p.move();
            if (p.isOffscreen()) it.remove();
        }

        if (System.currentTimeMillis() - lastAlienMoveTime > alienMoveInterval) {
            boolean wallHit = false;
            for (Alien alien : aliens) {
                alien.x += alienDirection * alienSpeed;
                if (alien.x > 22 || alien.x < -22) wallHit = true;
                if (alien.y <= player.y + player.size) gameState = GameState.GAME_OVER;
            }
            if (wallHit) {
                alienDirection *= -1;
                for (Alien alien : aliens) alien.y -= 0.5f;
            }
            lastAlienMoveTime = System.currentTimeMillis();
        }
        
        particles.forEach(Particle::update);
        particles.removeIf(Particle::isDead);
        checkCollisions();
    }

    private void render(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        GLU glu = new GLU();

        gl.glClear(GL2.GL_COLOR_BUFFER_BIT | GL2.GL_DEPTH_BUFFER_BIT);
        gl.glLoadIdentity();
        glu.gluLookAt(0.0, -5.0, 35.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0);

        if(player.health > 0) player.render(gl);
        aliens.forEach(a -> a.render(gl));
        projectiles.forEach(p -> p.render(gl));
        bunkers.forEach(b -> b.render(gl));
        particles.forEach(p -> p.render(gl));
        
        drawHealthBar(gl, drawable.getSurfaceWidth(), drawable.getSurfaceHeight());

        textRenderer.beginRendering(drawable.getSurfaceWidth(), drawable.getSurfaceHeight());
        textRenderer.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        textRenderer.draw("Score: " + score, 10, drawable.getSurfaceHeight() - 40);
        
        if (gameState == GameState.GAME_OVER) {
            textRenderer.setColor(1.0f, 0.2f, 0.2f, 1.0f);
            String gameOverMsg = "GAME OVER";
            Rectangle bounds = textRenderer.getBounds(gameOverMsg).getBounds();
            int x = (drawable.getSurfaceWidth() - bounds.width) / 2;
            int y = (drawable.getSurfaceHeight() - bounds.height) / 2;
            textRenderer.draw(gameOverMsg, x, y);

            String restartMsg = "Appuyez sur 'R' pour recommencer";
            bounds = textRenderer.getBounds(restartMsg).getBounds();
            x = (drawable.getSurfaceWidth() - bounds.width) / 2;
            textRenderer.draw(restartMsg, x, y - 50);
        }
        textRenderer.endRendering();
        
        gl.glFlush();
    }
    
    private void drawHealthBar(GL2 gl, int width, int height) {
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glPushMatrix();
        gl.glLoadIdentity();
        gl.glOrtho(0, width, 0, height, -1, 1);
        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glPushMatrix();
        gl.glLoadIdentity();
        gl.glPushAttrib(GL2.GL_LIGHTING_BIT);
        gl.glDisable(GL2.GL_LIGHTING);

        float barWidth = 200; float barHeight = 20;
        float x = width - barWidth - 20; float y = height - barHeight - 20;

        gl.glColor3f(1.0f, 0.0f, 0.0f);
        gl.glBegin(GL2.GL_QUADS);
        gl.glVertex2f(x, y); gl.glVertex2f(x + barWidth, y);
        gl.glVertex2f(x + barWidth, y + barHeight); gl.glVertex2f(x, y + barHeight);
        gl.glEnd();
        
        float healthPercentage = (float) player.health / player.maxHealth;
        gl.glColor3f(0.0f, 1.0f, 0.0f);
        gl.glBegin(GL2.GL_QUADS);
        gl.glVertex2f(x, y); gl.glVertex2f(x + barWidth * healthPercentage, y);
        gl.glVertex2f(x + barWidth * healthPercentage, y + barHeight); gl.glVertex2f(x, y + barHeight);
        gl.glEnd();

        gl.glPopAttrib();
        gl.glMatrixMode(GL2.GL_PROJECTION);
        gl.glPopMatrix();
        gl.glMatrixMode(GL2.GL_MODELVIEW);
        gl.glPopMatrix();
    }

    private void checkCollisions() {
        if(gameState != GameState.PLAYING) return;

        List<Projectile> projectilesToRemove = new ArrayList<>();
        List<Alien> aliensToRemove = new ArrayList<>();

        for (Projectile p : projectiles) {
            if (p.isPlayerShot) {
                for (Alien a : aliens) {
                    if (p.isCollidingWith(a)) {
                        projectilesToRemove.add(p);
                        aliensToRemove.add(a);
                        createExplosion(a.x, a.y, a.z, 0.8f, 0.8f, 0.1f);
                        score += a.getPoints();
                    }
                }
            } else {
                if (!player.isInvincible() && p.isCollidingWith(player)) {
                    projectilesToRemove.add(p);
                    player.takeHit();
                    createExplosion(player.x, player.y, player.z, 1.0f, 0.5f, 0.2f);
                    if (player.health <= 0) gameState = GameState.GAME_OVER;
                }
                for (Bunker b : bunkers) {
                    CubeBunker hitCube = b.checkCollision(p);
                    if (hitCube != null) {
                        projectilesToRemove.add(p);
                        createExplosion(hitCube.x, hitCube.y, hitCube.z, 0.3f, 1.0f, 0.3f);
                    }
                }
            }
        }

        projectiles.removeAll(projectilesToRemove);
        aliens.removeAll(aliensToRemove);
        
        if (new Random().nextInt(100) < 2 && !aliens.isEmpty() && gameState == GameState.PLAYING) {
            Alien shooter = aliens.get(new Random().nextInt(aliens.size()));
            projectiles.add(new Projectile(shooter.x, shooter.y - 1, shooter.z, false));
        }
    }

    public void createExplosion(float x, float y, float z, float r, float g, float b){
        for(int i = 0; i < 20; i++) particles.add(new Particle(x, y, z, r, g, b));
    }

    @Override public void dispose(GLAutoDrawable drawable) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if(gameState == GameState.PLAYING) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT: movingLeft = true; break;
                case KeyEvent.VK_RIGHT: movingRight = true; break;
                case KeyEvent.VK_SPACE:
                    long now = System.currentTimeMillis();
                    if (now - lastShotTime > shotCooldown && projectiles.stream().noneMatch(p -> p.isPlayerShot)) {
                         projectiles.add(new Projectile(player.x, player.y + 1, player.z, true));
                         lastShotTime = now;
                    }
                    break;
            }
        } else if (gameState == GameState.GAME_OVER && e.getKeyCode() == KeyEvent.VK_R) {
            initializeGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT: movingLeft = false; break;
            case KeyEvent.VK_RIGHT: movingRight = false; break;
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
}
