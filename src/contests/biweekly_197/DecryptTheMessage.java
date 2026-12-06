package contests.biweekly_197;

// https://leetcode.com/problems/decrypt-the-message/
public class DecryptTheMessage {
    public String decryptMessage(String s) {
        String[] tokens = s.split(" ");
        StringBuilder result = new StringBuilder();
        int size = tokens.length;
        for (int i = 0; i < size; i++) {
            String[] value = tokens[i].split("#");
            char[] message = value[0].toCharArray();
            int key = Integer.parseInt(value[1]);
            key = Math.floorMod(key, 26);
            int length = message.length;
            for (int j = 0; j < length; j++)
                message[j] = (char) ('a' + (message[j] - 'a' - key + 26) % 26);
            result.append(new String(message));
            if (i < size-1)
                result.append(" ");
        }
        return result.toString();
    }

    /*
     * Revision Note — Decrypt the Message (Medium, Biweekly Contest 197)
     *
     * Pattern: string parsing plus a Caesar shift.
     *
     * Key insight: shifting back by key is the same as shifting back by key % 26. Reduce the key
     * first. Then (c - 'a' - shift + 26) % 26 stays in 0..25, because shift < 26 makes the inner
     * value positive.
     *
     * Gotchas:
     *  - Reduce the key before subtracting it. Without that, a large key makes c - 'a' - key + 26
     *    negative. Java's % keeps the sign of the left operand, so the result is a character below
     *    'a'. Test 4's key is 10^9, which is 12 mod 26.
     *  - A key that is a multiple of 26 leaves the word unchanged (Test 3).
     *  - Shifting back past 'a' wraps to 'z' (Example 1).
     *  - The key is at most 10^9, which fits in an int (2^31 - 1 is about 2.1·10^9), so parseInt is
     *    safe. The key is never negative, so key % 26 would do the same job as floorMod.
     *  - Spaces go only between words: the i < size - 1 guard. String.join(" ", words) does the same.
     *
     * Complexity: O(n) time and O(n) space for the tokens and the output. split(" ") and split("#")
     * use String's single-character fast path, so no regex is compiled.
     *
     * Template:
     *   for token in s.split(" "):
     *       word, key = token.split("#"); shift = key % 26
     *       for c in word: out += 'a' + (c - 'a' - shift + 26) % 26
     *   join the words with " "
     *
     * Alternative: one pass over the characters, no split. Collect letters until '#'. Then read the
     * digits into key = (key * 10 + d) % 26, which works for keys of any length. At a space or the
     * end of the string, write out the shifted letters.
     */
    public static void main(String[] args) {
        DecryptTheMessage D = new DecryptTheMessage();

        // Test 1: LeetCode example 1 — 'a' shifted back by one wraps to 'z'
        System.out.println("Test 1: " + D.decryptMessage("abc#1") + " (Expected: zab)");

        // Test 2: LeetCode example 2 — 27 is 1 mod 26; the words keep their order and single spaces
        System.out.println("Test 2: " + D.decryptMessage("az#2 bcd#27") + " (Expected: yx abc)");

        // Test 3: key 78 = 3 × 26 — a full number of turns leaves the word unchanged
        System.out.println("Test 3: " + D.decryptMessage("n#78") + " (Expected: n)");

        // Test 4: the largest key, 10^9 = 12 mod 26. Subtracting it unreduced gives a negative
        // remainder and characters below 'a'
        System.out.println("Test 4: " + D.decryptMessage("hello#1000000000") + " (Expected: vszzc)");

        // Test 5: three tokens, each with its own key — 25, 51 (= 25 mod 26) and 13
        System.out.println("Test 5: " + D.decryptMessage("zz#25 aa#51 m#13") + " (Expected: aa bb z)");
    }
}
