import javax.swing.*;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;
import java.util.List;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

/**
 * 遊戲面板 - 包含遊戲循環和渲染
 */
public class GamePanel extends JPanel {
    
    // 遊戲設置
    private static final int WIDTH = GameMap.GRID_WIDTH * GameMap.GRID_SIZE;
    private static final int HEIGHT = GameMap.GRID_HEIGHT * GameMap.GRID_SIZE;
    private static final int FPS = 60;
    private static final int FRAME_TIME = 1000 / FPS;
    
    // 遊戲物件
    private GameMap gameMap;
    private Player player;
    private List<Enemy> enemies;
    private List<Bullet> bullets;
    private GameState gameState;
    private BFSPathfinder pathfinder;
    private Random random;
    
    // 遊戲狀態
    private boolean gameRunning;
    private int enemySpawnCounter;
    private int enemySpawnInterval;
    
    // 雙緩衝
    private BufferedImage backBuffer;
    private Graphics2D backGraphics;
    
    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(30, 30, 40));
        setFocusable(true);
        setDoubleBuffered(true);
        
        // 初始化遊戲物件
        gameMap = new GameMap();
        pathfinder = new BFSPathfinder(gameMap);
        player = new Player(WIDTH / 2, HEIGHT / 2);
        enemies = new ArrayList<>();
        bullets = new ArrayList<>();
        gameState = new GameState();
        random = new Random();
        
        gameRunning = true;
        enemySpawnCounter = 0;
        enemySpawnInterval = 120;  // 每120幀生成一個敵機
        
        // 初始化雙緩衝
        backBuffer = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        backGraphics = backBuffer.createGraphics();
        backGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 設置鍵盤監聽
        addKeyListener(new KeyListener());
        
        // 啟動遊戲循環
        startGameLoop();
    }
    
    /**
     * 啟動遊戲循環
     */
    private void startGameLoop() {
        new Thread(() -> {
            long lastTime = System.currentTimeMillis();
            
            while (gameRunning) {
                long currentTime = System.currentTimeMillis();
                long deltaTime = currentTime - lastTime;
                
                if (deltaTime >= FRAME_TIME) {
                    update();
                    repaint();
                    lastTime = currentTime;
                }
                
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }).start();
    }
    
    /**
     * 更新遊戲邏輯
     */
    private void update() {
        if (gameState.getCurrentState() == GameState.State.PLAYING) {
            gameState.update();
            
            // 更新玩家
            player.update(WIDTH, HEIGHT);
            
            // 生成敵機
            spawnEnemies();
            
            // 更新敵機
            for (Enemy enemy : enemies) {
                if (enemy.isAlive()) {
                    enemy.update(player, WIDTH, HEIGHT);
                }
            }
            
            // 處理射擊
            if (player.canShoot()) {
                shootBullet();
                player.shoot();
            }
            
            // 更新子彈
            for (Bullet bullet : bullets) {
                if (bullet.isActive()) {
                    bullet.update(WIDTH, HEIGHT);
                }
            }
            
            // 碰撞檢測
            handleCollisions();
            
            // 清理不活躍的物件
            bullets.removeIf(b -> !b.isActive());
            enemies.removeIf(e -> !e.isAlive());
            
            // 檢查遊戲結束
            if (!player.isAlive()) {
                gameState.gameOver();
            }
        }
    }
    
    /**
     * 生成敵機
     */
    private void spawnEnemies() {
        enemySpawnCounter++;
        
        if (enemySpawnCounter >= enemySpawnInterval && 
            gameState.getRemainingEnemies() > 0) {
            
            // 隨機生成敵機位置（在屏幕邊緣）
            int spawnX, spawnY;
            int side = random.nextInt(4);
            
            switch (side) {
                case 0:  // 頂部
                    spawnX = random.nextInt(WIDTH - 50) + 25;
                    spawnY = -30;
                    break;
                case 1:  // 底部
                    spawnX = random.nextInt(WIDTH - 50) + 25;
                    spawnY = HEIGHT + 30;
                    break;
                case 2:  // 左側
                    spawnX = -30;
                    spawnY = random.nextInt(HEIGHT - 50) + 25;
                    break;
                default:  // 右側
                    spawnX = WIDTH + 30;
                    spawnY = random.nextInt(HEIGHT - 50) + 25;
                    break;
            }
            
            Enemy enemy = new Enemy(spawnX, spawnY, gameMap, pathfinder);
            enemies.add(enemy);
            gameState.setRemainingEnemies(gameState.getRemainingEnemies() - 1);
            enemySpawnCounter = 0;
        }
    }
    
    /**
     * 射擊
     */
    private void shootBullet() {
        // 朝向滑鼠或屏幕中心射擊
        Bullet bullet = new Bullet(
            player.getX() + player.getSize() / 2,
            player.getY() + player.getSize() / 2,
            WIDTH / 2,
            0
        );
        bullets.add(bullet);
    }
    
    /**
     * 碰撞檢測
     */
    private void handleCollisions() {
        // 子彈與敵機碰撞
        List<Integer> destroyedEnemies = CollisionManager.checkBulletEnemyCollision(bullets, enemies);
        for (int index : destroyedEnemies) {
            gameState.enemyDestroyed();
        }
        
        // 敵機與玩家碰撞
        List<Integer> collidingEnemies = CollisionManager.checkEnemyPlayerCollision(player, enemies);
        for (int index : collidingEnemies) {
            player.takeDamage(1);
        }
    }
    
    /**
     * 渲染遊戲
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // 清空後繪製緩衝
        backGraphics.setColor(getBackground());
        backGraphics.fillRect(0, 0, WIDTH, HEIGHT);
        
        // 繪製遊戲元素
        drawMap(backGraphics);
        drawEnemies(backGraphics);
        drawBullets(backGraphics);
        drawPlayer(backGraphics);
        drawUI(backGraphics);
        
        // 將後繪製緩衝複製到屏幕
        g.drawImage(backBuffer, 0, 0, this);
    }
    
    /**
     * 繪製地圖
     */
    private void drawMap(Graphics2D g) {
        g.setColor(new Color(100, 100, 120));
        MapNode[][] grid = gameMap.getGrid();
        
        for (int i = 0; i < gameMap.getGridWidth(); i++) {
            for (int j = 0; j < gameMap.getGridHeight(); j++) {
                if (grid[i][j].isObstacle) {
                    int pixelX = gameMap.gridToPixel(i);
                    int pixelY = gameMap.gridToPixel(j);
                    g.fillRect(pixelX, pixelY, GameMap.GRID_SIZE, GameMap.GRID_SIZE);
                }
            }
        }
        
        // 繪製網格線（可選）
        g.setColor(new Color(50, 50, 60));
        g.setStroke(new BasicStroke(0.5f));
        for (int i = 0; i <= gameMap.getGridWidth(); i++) {
            g.drawLine(i * GameMap.GRID_SIZE, 0, i * GameMap.GRID_SIZE, HEIGHT);
        }
        for (int j = 0; j <= gameMap.getGridHeight(); j++) {
            g.drawLine(0, j * GameMap.GRID_SIZE, WIDTH, j * GameMap.GRID_SIZE);
        }
    }
    
    /**
     * 繪製玩家
     */
    private void drawPlayer(Graphics2D g) {
        g.setColor(new Color(0, 200, 50));
        g.fillOval(player.getX(), player.getY(), player.getSize(), player.getSize());
        
        // 繪製玩家邊框
        g.setColor(new Color(0, 255, 100));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(player.getX(), player.getY(), player.getSize(), player.getSize());
    }
    
    /**
     * 繪製敵機
     */
    private void drawEnemies(Graphics2D g) {
        for (Enemy enemy : enemies) {
            if (enemy.isAlive()) {
                g.setColor(new Color(255, 50, 50));
                g.fillOval(enemy.getX(), enemy.getY(), enemy.getSize(), enemy.getSize());
                
                // 繪製敵機邊框
                g.setColor(new Color(255, 100, 100));
                g.setStroke(new BasicStroke(2f));
                g.drawOval(enemy.getX(), enemy.getY(), enemy.getSize(), enemy.getSize());
                
                // 繪製HP
                g.setColor(new Color(255, 0, 0));
                g.setFont(new Font("Arial", Font.BOLD, 10));
                g.drawString("HP:" + enemy.getHP(), enemy.getX() - 5, enemy.getY() - 5);
            }
        }
    }
    
    /**
     * 繪製子彈
     */
    private void drawBullets(Graphics2D g) {
        g.setColor(new Color(255, 255, 0));
        for (Bullet bullet : bullets) {
            if (bullet.isActive()) {
                g.fillOval(bullet.getX() - bullet.getSize() / 2,
                          bullet.getY() - bullet.getSize() / 2,
                          bullet.getSize(), bullet.getSize());
            }
        }
    }
    
    /**
     * 繪製UI信息
     */
    private void drawUI(Graphics2D g) {
        g.setColor(new Color(255, 255, 255));
        g.setFont(new Font("Arial", Font.BOLD, 16));
        
        // 分數
        g.drawString("Score: " + gameState.getScore(), 20, 30);
        
        // 級別
        g.drawString("Level: " + gameState.getLevel(), 20, 60);
        
        // HP
        g.drawString("HP: " + player.getHP() + "/" + player.getMaxHP(), 20, 90);
        
        // 敵機數量
        g.drawString("Enemies: " + enemies.size(), WIDTH - 200, 30);
        
        // 遊戲狀態
        if (gameState.getCurrentState() == GameState.State.GAME_OVER) {
            g.setColor(new Color(255, 0, 0));
            g.setFont(new Font("Arial", Font.BOLD, 48));
            String gameOverText = "GAME OVER";
            FontMetrics fm = g.getFontMetrics();
            int x = (WIDTH - fm.stringWidth(gameOverText)) / 2;
            int y = (HEIGHT / 2);
            g.drawString(gameOverText, x, y);
            
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.setColor(new Color(255, 255, 255));
            String restartText = "按 R 鍵重新開始";
            x = (WIDTH - fm.stringWidth(restartText)) / 2;
            g.drawString(restartText, x, y + 60);
        }
    }
    
    /**
     * 鍵盤監聽
     */
    private class KeyListener extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_R) {
                // 重新開始
                gameState.restart();
                player = new Player(WIDTH / 2, HEIGHT / 2);
                enemies.clear();
                bullets.clear();
                gameMap = new GameMap();
                pathfinder = new BFSPathfinder(gameMap);
                enemySpawnCounter = 0;
                return;
            }
            
            player.setKeyState(e.getKeyCode(), true);
        }
        
        @Override
        public void keyReleased(KeyEvent e) {
            player.setKeyState(e.getKeyCode(), false);
        }
    }
}
