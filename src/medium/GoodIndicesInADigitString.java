package medium;

import java.util.ArrayList;
import java.util.List;

// https://leetcode.com/problems/good-indices-in-a-digit-string/
public class GoodIndicesInADigitString {
    public List<Integer> goodIndices(String s) {
        int size = s.length();
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            String value = String.valueOf(i);
            int indexSize = value.length();
            if (i - indexSize + 1 >= 0 && value.equals(s.substring(i - indexSize + 1, i+1)))
                result.add(i);
        }
        return result;
    }

    /*
     * Revision Note — Good Indices in a Digit String (Medium)
     *
     * Pattern: direct check per index. The target string is fixed by i itself, so there's nothing to search.
     *
     * Key insight: "some substring ending at i equals str(i)" sounds like O(i) candidates, but a match
     *   must be exactly str(i).length() characters long. So there's ONE candidate per index:
     *   s[i - d + 1 .. i] where d = digits(i), and d <= 6 for n <= 1e5.
     *
     * Gotchas:
     *   - The bounds guard (i - d + 1 >= 0) never fires: i >= 10^(d-1) >= d - 1 always holds. It's harmless, though.
     *   - The answer is a List<Integer> in increasing order. Scanning i upward gives that for free.
     *   - Multi-digit hits need the digits to line up exactly: "...9101" has no good 10 or 11 (test 6).
     *     All ones hits every repunit index 1, 11, 111, ... (test 7).
     *
     * Complexity: O(n * d) = O(n log10 n) time, effectively O(n). O(d) temporary space per index, plus the output.
     *
     * Template:
     *   for i in 0..n-1:
     *       t = str(i); d = len(t)
     *       if s.regionMatches(i - d + 1, t, 0, d): add i     // regionMatches avoids the substring copy
     */
    public static void main(String[] args) {
        GoodIndicesInADigitString G = new GoodIndicesInADigitString();

        // Test 1: LeetCode example 1 — 0 is a one-digit hit; 11 and 12 are two-digit hits ("11" at s[10..11], "12" at s[11..12])
        System.out.println("Test 1: " + G.goodIndices("0234567890112") + " (Expected: [0, 11, 12])");

        // Test 2: LeetCode example 2 — s[i] == digit i at every index
        System.out.println("Test 2: " + G.goodIndices("01234") + " (Expected: [0, 1, 2, 3, 4])");

        // Test 3: LeetCode example 3 — every digit is shifted one place from its index, so there are no hits
        System.out.println("Test 3: " + G.goodIndices("12345") + " (Expected: [])");

        // Test 4: single character "0" — the smallest input, and index 0 matches
        System.out.println("Test 4: " + G.goodIndices("0") + " (Expected: [0])");

        // Test 5: single non-zero character — index 0 needs "0", so the result is empty
        System.out.println("Test 5: " + G.goodIndices("7") + " (Expected: [])");

        // Test 6: "0123456789" followed by "101" — at index 10 the window is "91", and at 11 it's "10" (one place late), so neither is good
        System.out.println("Test 6: " + G.goodIndices("0123456789101") + " (Expected: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9])");

        // Test 7: all ones, length 11112 — every repunit index (1, 11, ..., 11111) matches, up to a 5-digit window
        System.out.println("Test 7: " + G.goodIndices("1".repeat(11112)) + " (Expected: [1, 11, 111, 1111, 11111])");
    }
}
