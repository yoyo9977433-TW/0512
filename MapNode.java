/**
 * 地圖網格節點 - 用於 BFS 演算法
 */
public class MapNode {
    public int x;
    public int y;
    public boolean isObstacle;
    public MapNode parent;
    public int distance;
    
    public MapNode(int x, int y) {
        this.x = x;
        this.y = y;
        this.isObstacle = false;
        this.parent = null;
        this.distance = Integer.MAX_VALUE;
    }
    
    public void reset() {
        this.parent = null;
        this.distance = Integer.MAX_VALUE;
    }
}
