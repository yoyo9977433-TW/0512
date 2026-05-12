/**
 * 遊戲狀態管理
 */
public class GameState {
    public enum State {
        PLAYING, GAME_OVER, LEVEL_COMPLETE
    }
    
    private State currentState;
    private int score;
    private int level;
    private int waveEnemyCount;
    private int remainingEnemies;
    private int frameCounter;
    private int timeAliveFrames;
    
    public GameState() {
        this.currentState = State.PLAYING;
        this.score = 0;
        this.level = 1;
        this.waveEnemyCount = 3;
        this.remainingEnemies = waveEnemyCount;
        this.frameCounter = 0;
        this.timeAliveFrames = 0;
    }
    
    /**
     * 更新狀態
     */
    public void update() {
        frameCounter++;
        timeAliveFrames++;
        
        // 每60幀增加50分（生存獎勵）
        if (frameCounter % 60 == 0 && currentState == State.PLAYING) {
            score += 5;
        }
    }
    
    /**
     * 敵機被擊毀
     */
    public void enemyDestroyed() {
        score += 100;
        remainingEnemies--;
        
        // 檢查是否通過本關
        if (remainingEnemies <= 0) {
            currentState = State.LEVEL_COMPLETE;
            nextLevel();
        }
    }
    
    /**
     * 進入下一關
     */
    public void nextLevel() {
        level++;
        waveEnemyCount = 3 + (level - 1);
        remainingEnemies = waveEnemyCount;
        currentState = State.PLAYING;
    }
    
    /**
     * 遊戲結束
     */
    public void gameOver() {
        currentState = State.GAME_OVER;
    }
    
    /**
     * 重新開始遊戲
     */
    public void restart() {
        currentState = State.PLAYING;
        score = 0;
        level = 1;
        waveEnemyCount = 3;
        remainingEnemies = waveEnemyCount;
        frameCounter = 0;
        timeAliveFrames = 0;
    }
    
    // Getters and Setters
    public State getCurrentState() {
        return currentState;
    }
    
    public void setCurrentState(State state) {
        currentState = state;
    }
    
    public int getScore() {
        return score;
    }
    
    public void setScore(int score) {
        this.score = score;
    }
    
    public int getLevel() {
        return level;
    }
    
    public int getWaveEnemyCount() {
        return waveEnemyCount;
    }
    
    public int getRemainingEnemies() {
        return remainingEnemies;
    }
    
    public void setRemainingEnemies(int count) {
        remainingEnemies = count;
    }
}
