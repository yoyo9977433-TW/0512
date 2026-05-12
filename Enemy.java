import java.util.*;

/**
 * 敵機類
 * 使用 BFS 演算法追蹤玩家
 */
public class Enemy {
    private int x, y;
    private int size;
    private int speed;
    private int maxHP;
    private int currentHP;
    private int gridX, gridY;
    private int targetGridX, targetGridY;
    
    private List<int[]> currentPath;
    private int pathIndex;
    private int pathUpdateCounter;
    private int pathUpdateInterval;
    
    private GameMap gameMap;
    private BFSPathfinder pathfinder;
    private Random random;
    
    public Enemy(int startX, int startY, GameMap gameMap, BFSPathfinder pathfinder) {
        this.x = startX;
        this.y = startY;
        this.size = 25;
        this.speed = 3;
        this.maxHP = 2;
        this.currentHP = maxHP;
        this.gameMap = gameMap;
        this.pathfinder = pathfinder;
        this.currentPath = new ArrayList<>();
        this.pathIndex = 0;
        this.pathUpdateCounter = 0;
        this.pathUpdateInterval = 30;  // 每30幀更新一次路徑
        this.random = new Random();
        
        updateGridPosition();
    }
    
    /**
     * 更新敵機位置
     */
    public void update(Player player, int screenWidth, int screenHeight) {
        // 每隔一段時間更新尋路
        pathUpdateCounter++;
        if (pathUpdateCounter >= pathUpdateInterval) {
            pathUpdateCounter = 0;
            updatePath(player);
        }
        
        // 沿著路徑移動
        moveAlongPath(screenWidth, screenHeight);
        updateGridPosition();
    }
    
    /**
     * 使用 BFS 更新追蹤路徑
     */
    private void updatePath(Player player) {
        int playerGridX = gameMap.pixelToGrid(player.getX() + player.getSize() / 2);
        int playerGridY = gameMap.pixelToGrid(player.getY() + player.getSize() / 2);
        
        // 確保在網格範圍內
        playerGridX = Math.max(0, Math.min(playerGridX, gameMap.getGridWidth() - 1));
        playerGridY = Math.max(0, Math.min(playerGridY, gameMap.getGridHeight() - 1));
        
        // 執行 BFS 尋路
        currentPath = pathfinder.findPath(gridX, gridY, playerGridX, playerGridY);
        pathIndex = 0;
    }
    
    /**
     * 沿著路徑移動
     */
    private void moveAlongPath(int screenWidth, int screenHeight) {
        if (currentPath.isEmpty()) {
            // 隨機移動
            randomWalk(screenWidth, screenHeight);
            return;
        }
        
        if (pathIndex < currentPath.size()) {
            int[] nextGridPos = currentPath.get(pathIndex);
            int targetPixelX = gameMap.gridToPixel(nextGridPos[0]) + GameMap.GRID_SIZE / 2;
            int targetPixelY = gameMap.gridToPixel(nextGridPos[1]) + GameMap.GRID_SIZE / 2;
            
            // 移動至目標格子
            int dx = targetPixelX - (x + size / 2);
            int dy = targetPixelY - (y + size / 2);
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance < speed) {
                x = targetPixelX - size / 2;
                y = targetPixelY - size / 2;
                pathIndex++;
            } else {
                x += (int)(dx / distance * speed);
                y += (int)(dy / distance * speed);
            }
        }
        
        // 邊界檢查
        x = Math.max(0, Math.min(x, screenWidth - size));
        y = Math.max(0, Math.min(y, screenHeight - size));
    }
    
    /**
     * 隨機行走（當沒有路徑時）
     */
    private void randomWalk(int screenWidth, int screenHeight) {
        if (random.nextInt(100) < 20) {  // 20% 的概率改變方向
            int dx = random.nextInt(3) - 1;
            int dy = random.nextInt(3) - 1;
            x += dx * speed;
            y += dy * speed;
        }
        
        x = Math.max(0, Math.min(x, screenWidth - size));
        y = Math.max(0, Math.min(y, screenHeight - size));
    }
    
    /**
     * 更新網格位置
     */
    private void updateGridPosition() {
        gridX = gameMap.pixelToGrid(x + size / 2);
        gridY = gameMap.pixelToGrid(y + size / 2);
        gridX = Math.max(0, Math.min(gridX, gameMap.getGridWidth() - 1));
        gridY = Math.max(0, Math.min(gridY, gameMap.getGridHeight() - 1));
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public int getSize() {
        return size;
    }
    
    public int getHP() {
        return currentHP;
    }
    
    public void takeDamage(int damage) {
        currentHP = Math.max(0, currentHP - damage);
    }
    
    public boolean isAlive() {
        return currentHP > 0;
    }
    
    /**
     * 檢查敵機是否與玩家碰撞
     */
    public boolean collidesWithPlayer(Player player) {
        int dx = (x + size / 2) - (player.getX() + player.getSize() / 2);
        int dy = (y + size / 2) - (player.getY() + player.getSize() / 2);
        int distance = (int)Math.sqrt(dx * dx + dy * dy);
        return distance < (size + player.getSize()) / 2;
    }
}
