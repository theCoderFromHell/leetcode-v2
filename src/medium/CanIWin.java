package medium;

// https://leetcode.com/problems/can-i-win/
public class CanIWin {
    public boolean canIWin(int maxChoosableInteger, int desiredTotal) {
        if (desiredTotal <= 0)
            return true;
        if (maxChoosableInteger * (maxChoosableInteger + 1) / 2 < desiredTotal)
            return false;
        int used = 0;
        Boolean[] dp = new Boolean[1 << (maxChoosableInteger + 1)];
        return canWin(used, dp, maxChoosableInteger, desiredTotal);
    }

    private boolean canWin(int used, Boolean[] dp, int maxChoosableInteger, int remaining) {
        if (remaining <= 0)
            return false;
        if (dp[used] != null)
            return dp[used];
        boolean win = false;
        for (int i = 1; i <= maxChoosableInteger ; i++) {
            if ((used >> i & 1) == 1)
                continue;
            if (i >= remaining || !canWin((used | 1 << i), dp, maxChoosableInteger, remaining - i)) {
                win = true;
                break;
            }
        }
        dp[used] = win;
        return dp[used];
    }

    /*
     * Revision Note — Can I Win (Medium)
     *
     * Pattern: game DP over a bitmask of used numbers, from the point of view of the player TO MOVE.
     *
     * Key insight: the state is just `used`. The remaining total is determined by it
     *   (desiredTotal - sum(used)), and whose turn it is doesn't matter because every state is
     *   asked from the mover's side. So:
     *     win(used) = exists unused i such that i >= remaining OR !win(used | 1 << i)
     *   i.e. win now, or hand the opponent a losing state.
     *
     * Gotchas (all hit during this session):
     *   - Check "is i unused?" BEFORE "does i win?". Otherwise a number that's already taken
     *     ends the game: (4, 9) returned true instead of false (test 9).
     *   - desiredTotal <= 0: already met before anyone moves -> true (test 2).
     *   - sum(1..m) < desiredTotal: nobody can ever win -> false (test 4). The recursion can't
     *     express "nobody wins" (an empty pool looks like a loss for the mover), so this has to be
     *     handled before recursing. With the guard in place, someone always wins before the pool runs out.
     *   - Cache BOTH outcomes in one line: dp[used] = win. Splitting it as `if (win) dp = true; dp = false;`
     *     overwrote every state with false.
     *   - Bit i for number i means a 1 << (m + 1) array (2M entries at m = 20). Using bit i-1 halves it.
     *
     * Complexity: O(2^m * m) time (2^m masks, m candidate picks each), O(2^m) memo + O(m) recursion depth.
     *
     * Template:
     *   if target <= 0: return true;  if m(m+1)/2 < target: return false
     *   win(used, rem):
     *       if memo[used] known: return it
     *       for i in 1..m, i not in used:
     *           if i >= rem or !win(used | 1<<i, rem - i): return memo[used] = true
     *       return memo[used] = false
     */
    public static void main(String[] args) {
        CanIWin C = new CanIWin();

        // Test 1: LeetCode example 1 — whatever player 1 picks (1..10), player 2 can reach 11 with the complement
        System.out.println("Test 1: " + C.canIWin(10, 11) + " (Expected: false)");

        // Test 2: LeetCode example 2 — desiredTotal 0 is met before any move, so player 1 wins
        System.out.println("Test 2: " + C.canIWin(10, 0) + " (Expected: true)");

        // Test 3: LeetCode example 3 — the first pick already reaches the target
        System.out.println("Test 3: " + C.canIWin(10, 1) + " (Expected: true)");

        // Test 4: 1 + ... + 5 = 15 < 50 — nobody can ever win, so false (the early-exit guard)
        System.out.println("Test 4: " + C.canIWin(5, 50) + " (Expected: false)");

        // Test 5: target = 1 + ... + 5 — every number gets picked; odd count, so player 1 makes the last pick
        System.out.println("Test 5: " + C.canIWin(5, 15) + " (Expected: true)");

        // Test 6: target = 1 + ... + 10 — every number gets picked; even count, so player 2 makes the last pick
        System.out.println("Test 6: " + C.canIWin(10, 55) + " (Expected: false)");

        // Test 7: mid-size pool — a real search over the memo
        System.out.println("Test 7: " + C.canIWin(18, 79) + " (Expected: true)");

        // Test 8: max constraint, target = 1 + ... + 20 — 2^21 memo slots; even count, so player 2 wins
        System.out.println("Test 8: " + C.canIWin(20, 210) + " (Expected: false)");

        // Test 9: small pool where an already-used number would otherwise "win" (legality check before the win check)
        System.out.println("Test 9: " + C.canIWin(4, 9) + " (Expected: false)");
    }
}
