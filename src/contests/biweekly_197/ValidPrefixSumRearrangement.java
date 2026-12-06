package contests.biweekly_197;

import java.util.Arrays;

// https://leetcode.com/problems/valid-prefix-sum-rearrangement/
public class ValidPrefixSumRearrangement {
    public int[] rearrangeArray(int[] nums, long k) {
        int size = nums.length;
        Arrays.sort(nums);
        long preSum = 0;
        for (int i = 0; i < size; i++) {
            preSum += nums[i];
            if (preSum == k) {
                if (i == size-1)
                    return new int[]{};
                else {
                    if (nums[size-1] != nums[i]) {
                        swap(nums, i, size - 1);
                        return nums;
                    }
                    int lastDifferent = i-1;
                    while (lastDifferent >= 0 && nums[lastDifferent] == nums[i])
                        lastDifferent--;
                    if (lastDifferent == -1)
                        return new int[]{};
                    swap(nums, lastDifferent, size-1);
                    return nums;
                }
            }
        }
        return nums;
    }

    private void swap(int[] nums, int i, int j) {
        int temp =  nums[i];
        nums[i] = nums[j];
        nums[j] = temp;
    }

    /*
     * Revision Note — Valid Prefix Sum Rearrangement (Medium, Biweekly Contest 197)
     *
     * Pattern: sort, then fix the one bad prefix with a single swap.
     *
     * Key insight: every value is positive, so prefix sums strictly increase and AT MOST ONE prefix
     * can equal k. Sort ascending, find that prefix at index i, and fix it with one swap:
     *  - If nums[last] != nums[i], swap them. Prefix i grows by nums[last] - nums[i] > 0, so it
     *    jumps past k, and every later prefix is larger again. Earlier prefixes don't change and are
     *    all below k.
     *  - If nums[last] == nums[i], then nums[i..last] are all equal, because the array is sorted.
     *    Swap the last smaller value, at j < i, to the end. Prefixes j..i-1 grow by
     *    d = nums[i] - nums[j], but d < nums[i], and prefix i-1 was k - nums[i], so they stay below k.
     *    Prefix i becomes k + d, and later prefixes are larger still.
     *  - If there is no smaller value, every value is the same, so every arrangement is this
     *    array: return [].
     *  - If the matching prefix is the last one, the total is k, and no order can change a total:
     *    return [].
     * The exact rule, checked by brute force: there is no answer iff sum == k, or all values equal v
     * with k % v == 0 and k / v <= n.
     *
     * Gotchas:
     *  - preSum must be a long. n · 10^9 reaches 10^14, and an int wraps after about 2.1·10^9, so it
     *    would never match k (Test 9).
     *  - All values equal: [] only when k is v, 2v, ..., nv (Test 7). Otherwise the array as it is
     *    works (Test 8).
     *  - Single element: [] iff it equals k (Tests 3 and 4).
     *  - The bad prefix's value can equal the maximum, so swapping with the end does nothing; that
     *    is why the second branch exists (Test 6).
     *  - It sorts nums in place and returns the same array. That is fine on LeetCode, but the
     *    caller's array is changed.
     *
     * Complexity: O(n log n) for the sort; the scan and the swap are O(n). Arrays.sort on an int[]
     * is in place, using O(log n) stack.
     *
     * Template:
     *   sort ascending; pre = 0
     *   for i in 0..n-1: pre += a[i]; if pre == k:
     *       if i == n - 1: return []
     *       if a[n-1] != a[i]: swap(i, n - 1); return a
     *       j = last index < i with a[j] != a[i]; if none: return []
     *       swap(j, n - 1); return a
     *   return a
     */
    public static void main(String[] args) {
        ValidPrefixSumRearrangement V = new ValidPrefixSumRearrangement();
        // Any valid arrangement is accepted. Each expected value is the one this sort-and-swap gives.

        // Test 1: LeetCode example 1 — sorted, the prefixes are 1, 3, 6, 10, none of them 5
        System.out.println("Test 1: " + Arrays.toString(V.rearrangeArray(new int[]{3, 1, 4, 2}, 5)) + " (Expected: [1, 2, 3, 4])");

        // Test 2: LeetCode example 2 — the total is k, and no order changes a total
        System.out.println("Test 2: " + Arrays.toString(V.rearrangeArray(new int[]{1, 2, 3}, 6)) + " (Expected: [])");

        // Test 3: one element equal to k
        System.out.println("Test 3: " + Arrays.toString(V.rearrangeArray(new int[]{5}, 5)) + " (Expected: [])");

        // Test 4: one element not equal to k
        System.out.println("Test 4: " + Arrays.toString(V.rearrangeArray(new int[]{5}, 3)) + " (Expected: [5])");

        // Test 5: the prefix 1 + 2 = 3 hits k; swapping 2 with the larger last value gives 1, 5, 8, 10
        System.out.println("Test 5: " + Arrays.toString(V.rearrangeArray(new int[]{1, 2, 3, 4}, 3)) + " (Expected: [1, 4, 3, 2])");

        // Test 6: the prefix 1 + 3 = 4 hits k, and the value that hits it (3) is also the last value, so
        // swapping with the end changes nothing. Moving the smaller 1 to the end gives 3, 6, 9, 10
        System.out.println("Test 6: " + Arrays.toString(V.rearrangeArray(new int[]{1, 3, 3, 3}, 4)) + " (Expected: [3, 3, 3, 1])");

        // Test 7: all values equal and k = 2v — every arrangement is the same array, and it hits k
        System.out.println("Test 7: " + Arrays.toString(V.rearrangeArray(new int[]{2, 2, 2}, 4)) + " (Expected: [])");

        // Test 8: all values equal but k isn't a multiple of 2 — the array as it is works
        System.out.println("Test 8: " + Arrays.toString(V.rearrangeArray(new int[]{2, 2, 2}, 3)) + " (Expected: [2, 2, 2])");

        // Test 9: the sum passes 2^31 — 3·10^9 is the total, so []. An int prefix would wrap and
        // return the array
        System.out.println("Test 9: " + Arrays.toString(V.rearrangeArray(new int[]{1000000000, 1000000000, 1000000000}, 3000000000L)) + " (Expected: [])");
    }
}
