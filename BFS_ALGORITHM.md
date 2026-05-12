# BFS (廣度優先搜索) 演算法詳細說明

## 目錄

1. [演算法概述](#演算法概述)
2. [核心概念](#核心概念)
3. [演算法流程](#演算法流程)
4. [代碼實現](#代碼實現)
5. [複雜度分析](#複雜度分析)
6. [在遊戲中的應用](#在遊戲中的應用)
7. [可視化示例](#可視化示例)
8. [優化技巧](#優化技巧)

## 演算法概述

### BFS 是什麼？

BFS (Breadth-First Search，廣度優先搜索) 是一種圖遍歷演算法，它按照距離從近到遠的順序訪問所有可達節點。在網格地圖上，BFS 可以找到從起點到終點的**最短路徑**。

### 特點

| 特性 | 說明 |
|------|------|
| **最短路徑** | 保證找到的路徑是最短的 |
| **時間複雜度** | O(W × H)，W為寬度，H為高度 |
| **空間複雜度** | O(W × H)，需要存儲訪問集合 |
| **適用場景** | 無權圖、網格地圖尋路 |

## 核心概念

### 1. 隊列 (Queue)

BFS 的核心是使用**隊列 (FIFO - First In First Out)**：

```
入隊 (Enqueue):     添加到隊尾
出隊 (Dequeue):     移除隊頭
```

```
隊列狀態示意：
[A, B, C, D]
 ↑           ↑
出隊      入隊
```

### 2. 訪問集合 (Visited Set)

用於記錄已訪問的節點，避免重複訪問：

```
visited = {(0,0), (0,1), (1,0), (1,1), ...}
```

### 3. 距離和父節點

- **距離 (distance)**: 從起點到該節點的最短距離
- **父節點 (parent)**: 用於回溯路徑

## 演算法流程

### 完整流程圖

```
開始
  ↓
初始化隊列，加入起點
標記起點為已訪問
  ↓
隊列非空？
  ├─ 否 → 路徑不存在，返回空
  │
  └─ 是
      ↓
    取出隊頭節點
      ↓
    是否到達終點？
      ├─ 是 → 回溯構建路徑
      │
      └─ 否
          ↓
        檢查四個方向的鄰接節點
          ↓
        對每個鄰接節點：
          ├─ 可行走且未訪問？
          │   ├─ 是 → 加入隊列，標記已訪問
          │   └─ 否 → 跳過
          └─ 返回 (繼續下個鄰接)
              ↓
            返回循環開始
```

### 具體步驟

1. **初始化**
   ```
   初始化隊列：queue = [起點]
   初始化訪問集合：visited = {起點}
   起點距離 = 0，父節點 = null
   ```

2. **循環遍歷**
   ```
   while (隊列非空):
       current = queue.pop()
       if current == 終點:
           找到路徑！返回
       
       for 每個方向 (上, 下, 左, 右):
           neighbor = 當前方向的鄰接節點
           if neighbor可行走 且 neighbor未訪問:
               queue.push(neighbor)
               visited.add(neighbor)
               neighbor.parent = current
               neighbor.distance = current.distance + 1
   ```

3. **回溯路徑**
   ```
   path = []
   current = 終點
   while current != null:
       path.prepend(current)
       current = current.parent
   return path
   ```

## 代碼實現

### 在遊戲中的實現 (BFSPathfinder.java)

```java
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
     * 尋找從起點到終點的最短路徑
     */
    public List<int[]> findPath(int startX, int startY, 
                               int endX, int endY) {
        List<int[]> path = new ArrayList<>();
        
        // 1. 重置狀態
        queue.clear();
        visited.clear();
        resetGridDistances();
        
        // 2. 檢查可行性
        if (!gameMap.isWalkable(startX, startY) || 
            !gameMap.isWalkable(endX, endY)) {
            return path;  // 返回空路徑
        }
        
        // 3. 初始化起點
        MapNode startNode = gameMap.getNode(startX, startY);
        startNode.distance = 0;
        queue.add(startNode);
        visited.add(startX + "," + startY);
        
        // 4. BFS 主循環
        boolean found = false;
        while (!queue.isEmpty() && !found) {
            MapNode current = queue.poll();
            
            // 檢查是否到達終點
            if (current.x == endX && current.y == endY) {
                found = true;
                break;
            }
            
            // 檢查四個方向
            int[][] directions = {{0, -1}, {0, 1}, 
                                 {-1, 0}, {1, 0}};
            
            for (int[] dir : directions) {
                int newX = current.x + dir[0];
                int newY = current.y + dir[1];
                String key = newX + "," + newY;
                
                // 檢查是否可行走且未訪問
                if (gameMap.isWalkable(newX, newY) && 
                    !visited.contains(key)) {
                    visited.add(key);
                    
                    MapNode neighbor = gameMap.getNode(newX, newY);
                    neighbor.distance = current.distance + 1;
                    neighbor.parent = current;
                    queue.add(neighbor);
                }
            }
        }
        
        // 5. 回溯構建路徑
        if (found) {
            path = buildPath(startX, startY, endX, endY);
        }
        
        return path;
    }
    
    /**
     * 從終點回溯到起點構建路徑
     */
    private List<int[]> buildPath(int startX, int startY, 
                                 int endX, int endY) {
        List<int[]> path = new ArrayList<>();
        MapNode current = gameMap.getNode(endX, endY);
        
        while (current != null && 
               !(current.x == startX && current.y == startY)) {
            path.add(0, new int[]{current.x, current.y});
            current = current.parent;
        }
        
        return path;
    }
}
```

## 複雜度分析

### 時間複雜度

- **最壞情況**: O(W × H)
  - 必須訪問地圖上的每個格子
  - W: 地圖寬度, H: 地圖高度
  
- **最好情況**: O(1)
  - 起點就是終點

- **平均情況**: O(W × H / 2) ≈ O(W × H)

### 空間複雜度

- **隊列**: O(W × H)
  - 最壞情況下，所有格子都在隊列中
  
- **訪問集合**: O(W × H)
  - 需要記錄所有已訪問的節點

- **總計**: O(W × H)

### 實際遊戲中的數據

在我們的遊戲中：
- 地圖大小: 20 × 15 = 300 格子
- 每個敵機每30幀更新一次路徑
- 每幀最多需要遍歷: ~300個節點
- 計算時間: < 1ms（現代計算機）

## 在遊戲中的應用

### 敵機AI使用BFS

```java
public class Enemy {
    private List<int[]> currentPath;
    private int pathUpdateCounter = 0;
    private int pathUpdateInterval = 30;  // 每30幀更新一次
    
    public void update(Player player, int screenWidth, 
                       int screenHeight) {
        // 每隔一段時間更新尋路
        pathUpdateCounter++;
        if (pathUpdateCounter >= pathUpdateInterval) {
            updatePath(player);
            pathUpdateCounter = 0;
        }
        
        // 沿著路徑移動
        moveAlongPath(screenWidth, screenHeight);
    }
    
    private void updatePath(Player player) {
        // 獲取玩家網格位置
        int playerGridX = gameMap.pixelToGrid(
            player.getX() + player.getSize() / 2);
        int playerGridY = gameMap.pixelToGrid(
            player.getY() + player.getSize() / 2);
        
        // 使用BFS尋路
        currentPath = pathfinder.findPath(
            gridX, gridY, playerGridX, playerGridY);
    }
}
```

### 性能優化

1. **不是每幀都計算**
   - 每30幀計算一次 (而不是每幀)
   - 節省計算量，敵機仍能有效追蹤

2. **路徑緩存**
   - 存儲當前路徑，逐步沿著路徑移動
   - 避免頻繁重新計算

3. **只檢查四方向**
   - 上、下、左、右 (不計算對角線)
   - 簡化計算，適合網格地圖

## 可視化示例

### 示例1: 簡單路徑

```
地圖 (S=起點, E=終點, #=障礙物, .=可行走)

初始狀態:
. . . . .
. # S . .
. # # . .
. . . # E
. . . . .

BFS 搜索過程 (按訪問順序):
. . . 4 5
. # 1 2 3
. # # 6 7
. 9 8 7 E
. . . . .

最終路徑:
. . . . .
. # S→→ .
. # # ↓ .
. . . ↓ E
. . . . .

路徑: S → (0,2) → (1,2) → (2,2) → (3,2) → (4,2) → E
共7步
```

### 示例2: 複雜障礙物

```
地圖:
S # . . . E
. # . # . .
. . . # . .
. . . # . .

搜索過程:
S # 2 3 4 E
1 # 2 # 4 5
1 2 3 # 4 5
1 2 3 # 4 5

路徑: S → 下 → 下 → 下 → 右 → 右 → 上 → 上 → 右 → E
```

## 優化技巧

### 1. A* 算法（高級）

如果BFS不夠快，可以考慮使用A*演算法：
- 使用啟發式函數（如曼哈頓距離）
- 優先搜索更可能到達終點的節點
- 時間複雜度更低（平均情況）

```java
// A* 的啟發式函數
int heuristic = Math.abs(x - endX) + Math.abs(y - endY);
```

### 2. 動態規劃

如果敵機在固定時間內追蹤同一玩家，可以緩存結果：

```java
// 使用哈希表緩存路徑
Map<String, List<int[]>> pathCache = new HashMap<>();
String cacheKey = startX + "," + startY + "," + 
                 endX + "," + endY;

if (pathCache.containsKey(cacheKey)) {
    return pathCache.get(cacheKey);
}
```

### 3. 多線程計算

在複雜的遊戲中，可以在後台線程計算路徑：

```java
new Thread(() -> {
    List<int[]> path = pathfinder.findPath(...);
    // 更新路徑
}).start();
```

## 總結

BFS演算法是網格地圖尋路的經典演算法：

✅ **優點**
- 簡單易實現
- 保證最短路徑
- 性能穩定
- 易於除錯

❌ **缺點**
- 無法直接處理加權圖
- 空間複雜度較高
- 無啟發式指導，可能搜索不必要的節點

🎮 **在遊戲中的應用**
- 敵機AI追蹤玩家
- NPC尋路
- 怪物智能移動
- 塔防遊戲的路徑規劃

---

**BFS演算法是遊戲AI的基礎，掌握好它就能創建更智能的遊戲敵人！** 🤖✨
