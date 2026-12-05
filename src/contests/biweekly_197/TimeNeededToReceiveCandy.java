package contests.biweekly_197;

// https://leetcode.com/problems/time-needed-to-receive-candy/
public class TimeNeededToReceiveCandy {
    public int candyDistribution(int numAdults, int numChildren) {
        int bob = numChildren + 1;
        int time = 0;
        while (true) {
            int toAdults = Math.min(4, numAdults);
            int toChildren = 12 - toAdults;
            if (bob <= toChildren)
                return time;
            numAdults -= toAdults;
            numChildren -= toChildren;
            bob = numChildren + 1;
            time += 5;
        }
    }

    /*
     * Revision Note — Time Needed to Receive Candy (Medium, Biweekly Contest 197)
     *
     * Pattern: simulation, one bag per loop iteration.
     *
     * Key insight: only the children's share matters to Bob. The adults take min(4, adults) and the
     * children get the rest of the 12. The other overflow, the children's spare candies going to the
     * adults, never needs simulating: it only happens when the children's queue is no longer than
     * its share, and then Bob is served in that bag anyway. So Bob gets his candy in the first bag
     * where his place in the queue is <= 12 - min(4, adults).
     *
     * Gotchas:
     *  - The first bag opens at minute 0, so the answer is 5 × (index of Bob's bag), not
     *    5 × (number of bags) (Tests 3 and 4).
     *  - Adults' unused candies go to the children. With 3 adults the children get 9, so Bob, 9th,
     *    is served at once (Test 6). With 4 adults they get 8 and he waits a bag (Test 7).
     *  - With no adults the children get all 12 (Test 5).
     *  - The adults can run out partway: they take 4, 4, 2, then 0, so the children get 8, 8, 10,
     *    then 12 (Test 8).
     *  - numChildren can't go negative: when the children's queue is no longer than its share, Bob
     *    is in it and the method returns before subtracting.
     *
     * Complexity: O((adults + children) / 12) iterations, at most 13 bags under the constraints
     * (Test 9). O(1) space.
     *
     * Template:
     *   pos = children + 1; t = 0
     *   loop: kids = 12 - min(4, adults)
     *         if pos <= kids: return t
     *         adults -= min(4, adults); pos -= kids; t += 5
     *
     * Alternative: a closed form in O(1). The first adults / 4 bags give the children 8 each. A
     * partial bag, if adults % 4 > 0, gives them 12 - adults % 4. Every bag after that gives 12.
     * Checked against the simulation for adults, children in 0..300.
     *   p = c + 1; full = a / 4
     *   if (p <= 8 * full) return 5 * ((p + 7) / 8 - 1);
     *   p -= 8 * full; t = full
     *   if (a % 4 > 0) { if (p <= 12 - a % 4) return 5 * t; p -= 12 - a % 4; t++; }
     *   return 5 * (t + (p + 11) / 12 - 1);
     */
    public static void main(String[] args) {
        TimeNeededToReceiveCandy T = new TimeNeededToReceiveCandy();

        // Test 1: LeetCode example 1 — Bob is 16th; 8 children are served at minute 0, so he is 8th at minute 5
        System.out.println("Test 1: " + T.candyDistribution(9, 15) + " (Expected: 5)");

        // Test 2: LeetCode example 2 — only 2 adults are left for the second bag, so the children get 10
        System.out.println("Test 2: " + T.candyDistribution(6, 16) + " (Expected: 5)");

        // Test 3: LeetCode example 3 — everyone fits in the first bag
        System.out.println("Test 3: " + T.candyDistribution(7, 3) + " (Expected: 0)");

        // Test 4: nobody but Bob — the first bag opens at minute 0
        System.out.println("Test 4: " + T.candyDistribution(0, 0) + " (Expected: 0)");

        // Test 5: no adults — the children get all 12, and Bob is 13th, so he gets the second bag
        System.out.println("Test 5: " + T.candyDistribution(0, 12) + " (Expected: 5)");

        // Test 6: 3 adults leave one spare candy for the children, who get 9, so Bob (9th) gets one at once
        System.out.println("Test 6: " + T.candyDistribution(3, 8) + " (Expected: 0)");

        // Test 7: 4 adults take their full share, so the children get 8 and Bob (9th) waits a bag
        System.out.println("Test 7: " + T.candyDistribution(4, 8) + " (Expected: 5)");

        // Test 8: the adults run out partway — they take 4, 4, 2, then none, so the children get 8,
        // 8, 10 and then 12. Bob (31st) is 5th at the fourth bag, minute 15
        System.out.println("Test 8: " + T.candyDistribution(10, 30) + " (Expected: 15)");

        // Test 9: both at the maximum — the adults never run out, so the children get 8 per bag, and
        // Bob (101st) needs the 13th bag
        System.out.println("Test 9: " + T.candyDistribution(100, 100) + " (Expected: 60)");
    }
}
