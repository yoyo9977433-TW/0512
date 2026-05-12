import javax.swing.*;

/**
 * 2D飛機射擊遊戲 - 主程式入口
 * 
 * 技術棧：
 * - Java 17+
 * - Java Swing (GUI)
 * - BFS演算法 (敵機AI追蹤)
 * 
 * 遊戲特點：
 * - 玩家可使用 WASD 或方向鍵移動
 * - 按空白鍵射擊
 * - 敵機使用BFS演算法在網格地圖上智能追蹤玩家
 * - 地圖包含會阻擋移動的障礙物
 * - 擊毀敵機得100分，存活時間也能獲得分數
 * - 按 R 鍵重新開始遊戲
 */
public class d13 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame());
    }
}
