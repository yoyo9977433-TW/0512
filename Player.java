/**
 * 玩家類
 */
public class Player {
    private int x, y;
    private int speed;
    private int size;
    private int maxHP;
    private int currentHP;
    private boolean[] keys;
    
    // 射擊冷卻
    private int shootCooldown;
    private int shootCooldownMax;
    
    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.speed = 5;
        this.size = 30;
        this.maxHP = 3;
        this.currentHP = maxHP;
        this.keys = new boolean[256];
        this.shootCooldown = 0;
        this.shootCooldownMax = 15;
    }
    
    /**
     * 更新玩家位置
     */
    public void update(int screenWidth, int screenHeight) {
        int newX = x;
        int newY = y;
        
        // W 或上箭頭
        if (keys['W'] || keys['w']) {
            newY -= speed;
        }
        // S 或下箭頭
        if (keys['S'] || keys['s']) {
            newY += speed;
        }
        // A 或左箭頭
        if (keys['A'] || keys['a']) {
            newX -= speed;
        }
        // D 或右箭頭
        if (keys['D'] || keys['d']) {
            newX += speed;
        }
        
        // 邊界檢查
        newX = Math.max(0, Math.min(newX, screenWidth - size));
        newY = Math.max(0, Math.min(newY, screenHeight - size));
        
        x = newX;
        y = newY;
        
        // 更新射擊冷卻
        if (shootCooldown > 0) {
            shootCooldown--;
        }
    }
    
    /**
     * 檢查是否可以射擊
     */
    public boolean canShoot() {
        return shootCooldown <= 0 && (keys[' '] || keys[32]);
    }
    
    /**
     * 執行射擊
     */
    public void shoot() {
        shootCooldown = shootCooldownMax;
    }
    
    public int getX() {
        return x;
    }
    
    public int getY() {
        return y;
    }
    
    public void setX(int x) {
        this.x = x;
    }
    
    public void setY(int y) {
        this.y = y;
    }
    
    public int getSize() {
        return size;
    }
    
    public int getHP() {
        return currentHP;
    }
    
    public int getMaxHP() {
        return maxHP;
    }
    
    public void takeDamage(int damage) {
        currentHP = Math.max(0, currentHP - damage);
    }
    
    public boolean isAlive() {
        return currentHP > 0;
    }
    
    public void setKeyState(int keyCode, boolean pressed) {
        if (keyCode >= 0 && keyCode < 256) {
            keys[keyCode] = pressed;
        }
    }
    
    public void heal(int amount) {
        currentHP = Math.min(maxHP, currentHP + amount);
    }
}
