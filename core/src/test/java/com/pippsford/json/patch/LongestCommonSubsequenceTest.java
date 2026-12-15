package com.pippsford.json.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

public class LongestCommonSubsequenceTest {

  private static List<Character> chars(String s) {
    List<Character> list = new ArrayList<>();
    for (char c : s.toCharArray()) {
      list.add(c);
    }
    return list;
  }


  private static boolean isSubsequence(List<?> sub, List<?> list) {
    int pos = 0;
    for (Object o : list) {
      if (pos < sub.size() && sub.get(pos).equals(o)) {
        pos++;
      }
    }
    return pos == sub.size();
  }


  /** A deliberately different algorithm: memoised recursion from the front, giving only the length. */
  private static int referenceLength(List<Character> a, List<Character> b) {
    int[][] memo = new int[a.size() + 1][b.size() + 1];
    for (int[] row : memo) {
      java.util.Arrays.fill(row, -1);
    }
    return referenceLength(a, 0, b, 0, memo);
  }


  private static int referenceLength(List<Character> a, int i, List<Character> b, int j, int[][] memo) {
    if (i == a.size() || j == b.size()) {
      return 0;
    }
    if (memo[i][j] >= 0) {
      return memo[i][j];
    }
    int result;
    if (a.get(i).equals(b.get(j))) {
      result = 1 + referenceLength(a, i + 1, b, j + 1, memo);
    } else {
      result = Math.max(referenceLength(a, i + 1, b, j, memo), referenceLength(a, i, b, j + 1, memo));
    }
    memo[i][j] = result;
    return result;
  }


  @Test
  public void knownResults() {
    assertEquals(4, LongestCommonSubsequence.of(chars("ABCBDAB"), chars("BDCABA")).size());
    assertEquals(chars("ACE"), LongestCommonSubsequence.of(chars("ABCDE"), chars("ACE")));
    assertEquals(chars("abc"), LongestCommonSubsequence.of(chars("abc"), chars("abc")));
    assertEquals(List.of(), LongestCommonSubsequence.of(chars("abc"), chars("xyz")));
    assertEquals(List.of(), LongestCommonSubsequence.of(chars(""), chars("xyz")));
    assertEquals(List.of(), LongestCommonSubsequence.of(chars("abc"), chars("")));
    assertEquals(List.of(), LongestCommonSubsequence.of(chars(""), chars("")));
  }


  @Test
  public void randomisedAgainstReference() {
    Random random = new Random(20260101L);
    for (int iteration = 0; iteration < 3000; iteration++) {
      List<Character> a = randomList(random);
      List<Character> b = randomList(random);
      List<Character> lcs = LongestCommonSubsequence.of(a, b);
      assertEquals(referenceLength(a, b), lcs.size(), a + " vs " + b);
      assertTrue(isSubsequence(lcs, a), a + " vs " + b + " gave " + lcs);
      assertTrue(isSubsequence(lcs, b), a + " vs " + b + " gave " + lcs);
      // Deterministic
      assertEquals(lcs, LongestCommonSubsequence.of(a, b));
    }
  }


  private static List<Character> randomList(Random random) {
    int length = random.nextInt(14);
    // A small alphabet makes repeats and ties common, which is the interesting case.
    int alphabet = 2 + random.nextInt(4);
    List<Character> list = new ArrayList<>(length);
    for (int i = 0; i < length; i++) {
      list.add((char) ('a' + random.nextInt(alphabet)));
    }
    return list;
  }

}
