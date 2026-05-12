import java.util.*;

/**
 * 碰撞管理器
 */
public class CollisionManager {
    
    /**
     * 檢查子彈是否擊中敵機
     */
    public static List<Integer> checkBulletEnemyCollision(List<Bullet> bullets, List<Enemy> enemies) {
        List<Integer> destroyedEnemyIndices = new ArrayList<>();
        
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            if (!enemy.isAlive()) continue;
            
            for (Bullet bullet : bullets) {
                if (!bullet.isActive()) continue;
                
                if (bullet.collidesWith(enemy.getX() + enemy.getSize() / 2,
                                      enemy.getY() + enemy.getSize() / 2,
                                      enemy.getSize() / 2)) {
                    enemy.takeDamage(1);
                    bullet.deactivate();
                    
                    if (!enemy.isAlive()) {
                        destroyedEnemyIndices.add(i);
                    }
                    break;
                }
            }
        }
        
        return destroyedEnemyIndices;
    }
    
    /**
     * 檢查敵機是否與玩家碰撞
     */
    public static List<Integer> checkEnemyPlayerCollision(Player player, List<Enemy> enemies) {
        List<Integer> collidingEnemyIndices = new ArrayList<>();
        
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy = enemies.get(i);
            if (enemy.isAlive() && enemy.collidesWithPlayer(player)) {
                collidingEnemyIndices.add(i);
            }
        }
        
        return collidingEnemyIndices;
    }
    
    /**
     * 檢查玩家是否與障礙物碰撞
     */
    public static boolean checkPlayerObstacleCollision(Player player, GameMap map) {
        int playerGridX = map.pixelToGrid(player.getX() + player.getSize() / 2);
        int playerGridY = map.pixelToGrid(player.getY() + player.getSize() / 2);
        
        // 檢查周圍網格是否有障礙物
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int checkX = playerGridX + dx;
                int checkY = playerGridY + dy;
                
                if (!map.isWalkable(checkX, checkY)) {
                    return true;
                }
            }
        }
        
        return false;
    }
}
