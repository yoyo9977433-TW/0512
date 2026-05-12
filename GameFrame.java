import javax.swing.*;

/**
 * 主遊戲視窗框架
 */
public class GameFrame extends JFrame {
    
    public GameFrame() {
        setTitle("2D飛機射擊遊戲 - BFS智能敵機");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        GamePanel gamePanel = new GamePanel();
        add(gamePanel);
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame());
    }
}
