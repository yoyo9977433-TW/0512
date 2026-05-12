/**
 * 子彈類
 */
public class Bullet {
    private int x, y;
    private int speedX, speedY;
    private int size;
    private boolean active;
    
    public static final int SPEED = 8;
    
    public Bullet(int x, int y, int targetX, int targetY) {
        this.x = x;
        this.y = y;
        this.size = 8;
        this.active = true;
        
        // 計算方向
        int dx = targetX - x;
        int dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            this.speedX = (int)(dx / distance * SPEED);
            this.speedY = (int)(dy / distance * SPEED);
        } else {
            this.speedX = 0;
            this.speedY = SPEED;
        }
    }
    
    /**
     * 更新子彈位置
     */
    public void update(int screenWidth, int screenHeight) {
        x += speedX;
        y += speedY;
        
        // 檢查是否出屏
        if (x < 0 || x > screenWidth || y < 0 || y > screenHeight) {
            active = false;
        }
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
    
    public boolean isActive() {
        return active;
    }
    
    public void deactivate() {
        active = false;
    }
    
    /**
     * 檢查子彈是否與矩形碰撞
     */
    public boolean collidesWith(int objX, int objY, int objSize) {
        return (x >= objX - objSize && x <= objX + objSize &&
                y >= objY - objSize && y <= objY + objSize);
    }
}
