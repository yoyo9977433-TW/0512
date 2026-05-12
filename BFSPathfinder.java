import java.util.*;

/**
 * BFS 尋路演算法
 * 用於計算敵機追蹤玩家的最短路徑
 */
public class BFSPathfinder {
    private GameMap gameMap;
    private Queue<MapNode> queue;
    private Set<String> visited;
    
    public BFSPathfinder(GameMap gameMap) {
        this.gameMap = gameMap;
        this.queue = new LinkedList<>();
        this.visited = new HashSet<>();
    }
    
    /**
     * 執行 BFS 尋找從起點到終點的最短路徑
     * @param startX 起點網格X坐標
     * @param startY 起點網格Y坐標
     * @param endX 終點網格X坐標
     * @param endY 終點網格Y坐標
     * @return 路徑列表（第一個元素是下一步應該走的方向）
     */
    public List<int[]> findPath(int startX, int startY, int endX, int endY) {
        List<int[]> path = new ArrayList<>();
        
        // 重置狀態
        queue.clear();
        visited.clear();
        resetGridDistances();
        
        // 如果起點或終點不可行走，返回空路徑
        if (!gameMap.isWalkable(startX, startY) || !gameMap.isWalkable(endX, endY)) {
            return path;
        }
        
        // BFS 搜索
        MapNode startNode = gameMap.getNode(startX, startY);
        startNode.distance = 0;
        queue.add(startNode);
        visited.add(startX + "," + startY);
        
        boolean found = false;
        
        while (!queue.isEmpty() && !found) {
            MapNode current = queue.poll();
            
            // 檢查是否到達目標
            if (current.x == endX && current.y == endY) {
                found = true;
                break;
            }
            
            // 檢查四個方向（上、下、左、右）
            int[][] directions = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
            
            for (int[] dir : directions) {
                int newX = current.x + dir[0];
                int newY = current.y + dir[1];
                String key = newX + "," + newY;
                
                if (gameMap.isWalkable(newX, newY) && !visited.contains(key)) {
                    visited.add(key);
                    MapNode neighbor = gameMap.getNode(newX, newY);
                    neighbor.distance = current.distance + 1;
                    neighbor.parent = current;
                    queue.add(neighbor);
                }
            }
        }
        
        // 如果找到路徑，回溯構建路徑
        if (found) {
            path = buildPath(startX, startY, endX, endY);
        }
        
        return path;
    }
    
    /**
     * 從終點回溯到起點構建路徑
     */
    private List<int[]> buildPath(int startX, int startY, int endX, int endY) {
        List<int[]> path = new ArrayList<>();
        MapNode current = gameMap.getNode(endX, endY);
        
        while (current != null && !(current.x == startX && current.y == startY)) {
            path.add(0, new int[]{current.x, current.y});
            current = current.parent;
        }
        
        return path;
    }
    
    /**
     * 重置所有網格的距離和父節點
     */
    private void resetGridDistances() {
        MapNode[][] grid = gameMap.getGrid();
        for (int i = 0; i < gameMap.getGridWidth(); i++) {
            for (int j = 0; j < gameMap.getGridHeight(); j++) {
                grid[i][j].reset();
            }
        }
    }
}
