import java.util.*;

/**
 * 遊戲地圖管理
 * 使用網格系統，包含障礙物、玩家、敵機位置
 */
public class GameMap {
    public static final int GRID_SIZE = 40;  // 每個格子40像素
    public static final int GRID_WIDTH = 20;  // 網格寬度
    public static final int GRID_HEIGHT = 15; // 網格高度
    
    private MapNode[][] grid;
    private Random random;
    
    public GameMap() {
        grid = new MapNode[GRID_WIDTH][GRID_HEIGHT];
        random = new Random();
        
        // 初始化網格
        for (int i = 0; i < GRID_WIDTH; i++) {
            for (int j = 0; j < GRID_HEIGHT; j++) {
                grid[i][j] = new MapNode(i, j);
            }
        }
        
        // 生成隨機障礙物
        generateObstacles();
    }
    
    private void generateObstacles() {
        int obstacleCount = (int)(GRID_WIDTH * GRID_HEIGHT * 0.15);
        for (int i = 0; i < obstacleCount; i++) {
            int x, y;
            do {
                x = random.nextInt(GRID_WIDTH);
                y = random.nextInt(GRID_HEIGHT);
            } while (grid[x][y].isObstacle || (x < 2 && y < 2) || (x > GRID_WIDTH - 3 && y > GRID_HEIGHT - 3));
            
            grid[x][y].isObstacle = true;
        }
    }
    
    public MapNode getNode(int gridX, int gridY) {
        if (gridX < 0 || gridX >= GRID_WIDTH || gridY < 0 || gridY >= GRID_HEIGHT) {
            return null;
        }
        return grid[gridX][gridY];
    }
    
    public boolean isWalkable(int gridX, int gridY) {
        if (gridX < 0 || gridX >= GRID_WIDTH || gridY < 0 || gridY >= GRID_HEIGHT) {
            return false;
        }
        return !grid[gridX][gridY].isObstacle;
    }
    
    public boolean setObstacle(int gridX, int gridY, boolean obstacle) {
        if (gridX < 0 || gridX >= GRID_WIDTH || gridY < 0 || gridY >= GRID_HEIGHT) {
            return false;
        }
        grid[gridX][gridY].isObstacle = obstacle;
        return true;
    }
    
    public int pixelToGrid(int pixel) {
        return pixel / GRID_SIZE;
    }
    
    public int gridToPixel(int grid) {
        return grid * GRID_SIZE;
    }
    
    public int getGridWidth() {
        return GRID_WIDTH;
    }
    
    public int getGridHeight() {
        return GRID_HEIGHT;
    }
    
    public int getPixelWidth() {
        return GRID_WIDTH * GRID_SIZE;
    }
    
    public int getPixelHeight() {
        return GRID_HEIGHT * GRID_SIZE;
    }
    
    public MapNode[][] getGrid() {
        return grid;
    }
}
