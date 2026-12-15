package com.pippsford.json.patch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Finds a longest common subsequence of two lists. Patch generation uses this to find the elements of an array that can stay where they are.
 *
 * <p>Any longest common subsequence is acceptable for creating a patch, but the same inputs always give the same result.</p>
 *
 * @author Simon Greatrix
 */
final class LongestCommonSubsequence {

  /** Classic dynamic programming solution for the part of the lists that differs. */
  private static <T> List<T> middle(List<? extends T> a, List<? extends T> b) {
    int n = a.size();
    int m = b.size();
    if (n == 0 || m == 0) {
      return List.of();
    }

    // lengths[i][j] is the length of the LCS of the suffixes a[i..] and b[j..].
    int[][] lengths = new int[n + 1][m + 1];
    for (int i = n - 1; i >= 0; i--) {
      for (int j = m - 1; j >= 0; j--) {
        if (Objects.equals(a.get(i), b.get(j))) {
          lengths[i][j] = lengths[i + 1][j + 1] + 1;
        } else {
          lengths[i][j] = Math.max(lengths[i + 1][j], lengths[i][j + 1]);
        }
      }
    }

    // Walk forwards through the table to recover the subsequence.
    List<T> result = new ArrayList<>(lengths[0][0]);
    int i = 0;
    int j = 0;
    while (i < n && j < m) {
      if (Objects.equals(a.get(i), b.get(j))) {
        result.add(a.get(i));
        i++;
        j++;
      } else if (lengths[i + 1][j] >= lengths[i][j + 1]) {
        i++;
      } else {
        j++;
      }
    }
    return Collections.unmodifiableList(result);
  }


  /**
   * Find a longest common subsequence of two lists. Elements are compared with {@link Object#equals(Object)}.
   *
   * @param a   the first list
   * @param b   the second list
   * @param <T> the type of the elements
   *
   * @return a new list containing a longest common subsequence
   */
  static <T> List<T> of(List<? extends T> a, List<? extends T> b) {
    int aEnd = a.size();
    int bEnd = b.size();

    // Typically the lists differ in only a few places, so strip the common prefix and suffix. This is cheap, and means the quadratic table is only
    // needed for the part that actually differs.
    int start = 0;
    while (start < aEnd && start < bEnd && Objects.equals(a.get(start), b.get(start))) {
      start++;
    }
    while (aEnd > start && bEnd > start && Objects.equals(a.get(aEnd - 1), b.get(bEnd - 1))) {
      aEnd--;
      bEnd--;
    }

    List<T> result = new ArrayList<>(a.subList(0, start));
    result.addAll(middle(a.subList(start, aEnd), b.subList(start, bEnd)));
    result.addAll(a.subList(aEnd, a.size()));
    return result;
  }


  private LongestCommonSubsequence() {
    // utility class
  }

}
