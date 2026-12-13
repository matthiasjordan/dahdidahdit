/****************************************************************************
 Dahdidahdit - an Android Morse trainer
 Copyright (C) 2021-2025 Matthias Jordan <matthias@paddlesandbugs.com>

 This program is free software: you can redistribute it and/or modify
 it under the terms of the GNU General Public License as published by
 the Free Software Foundation, either version 3 of the License, or
 (at your option) any later version.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU General Public License for more details.

 You should have received a copy of the GNU General Public License
 along with this program.  If not, see <https://www.gnu.org/licenses/>.
 ****************************************************************************/

package com.paddlesandbugs.dahdidahdit.text;

import androidx.annotation.NonNull;

import com.paddlesandbugs.dahdidahdit.Distribution;
import com.paddlesandbugs.dahdidahdit.MorseCode;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

public class TextTestUtils {

    public static final int MAX_CHARS_OUTPUT = 100;

    private static final int RUNS = 10000000;

    private static String previousCharacters;


    public static String getPreviousCharacters() {
        return previousCharacters;
    }


    /**
     * Gathers unique words from the string, splitting at space characters.
     *
     * @param str the input string
     * @return a set with the words in that string
     */
    @NonNull
    public static Set<String> uniqueWords(String str) {
        String[] words = str.split(" +");
        Set<String> uniqueWords = new HashSet<>();
        for (String word : words) {
            if (!word.isEmpty()) {
                uniqueWords.add(word.trim());
            }
        }
        final String uniqStr = uniqueWords.toString();
        System.out.println(uniqStr.substring(0, Math.min(uniqStr.length(), MAX_CHARS_OUTPUT)));
        return uniqueWords;
    }


    /**
     * Pulls a string of the given length from the generator, stopping at the first wordbreak after
     * that number.
     *
     * @param generator   the generator
     * @param charsToPull how many characters to pull
     * @return the string
     */
    @NonNull
    public static String pullString(TextGenerator generator, int charsToPull) {
        StringBuilder b = new StringBuilder();

        int i = 0;
        while (generator.hasNext()) {
            MorseCode.CharacterData c = generator.next().getChar();
            if ((i++ >= charsToPull) && c.equals(MorseCode.WORDBREAK)) {
                break;
            }
            b.append(c);
        }

        String res = b.toString();
        final int showCount = Math.min(res.length(), MAX_CHARS_OUTPUT);
        System.out.println("Chars pulled (first " + showCount + " of " + res.length() + " total): " + res.substring(0, showCount));
        return res;
    }


    /**
     * Pulls a string of the given length from the distribution.
     *
     * @param distribution the distribution
     * @param charsToPull  how many characters to pull
     * @return the string
     */
    @NonNull
    public static String pullString(Distribution<String> distribution, int charsToPull) {
        Distribution.Compiled<String> compiled = distribution.compile();
        StringBuilder b = new StringBuilder();

        for (int i = 0; (i < charsToPull); i++) {
            String c = compiled.next();
            b.append(c);
        }

        String res = b.toString();
        System.out.println("Chars pulled: " + res.substring(0, Math.min(res.length(), MAX_CHARS_OUTPUT)));
        return res;
    }


    public static MorseCode.CharacterList read(TextGenerator gen, int count) {
        MorseCode.CharacterList res = new MorseCode.MutableCharacterList();
        int i = 0;
        while (gen.hasNext()) {
            res.add(gen.next().getChar());

            if (++i == count) {
                gen.close();
            }
        }
        return res;
    }


    public static List<String> read(Distribution<String> distribution, int ngramsToPull) {
        Distribution.Compiled<String> compiled = distribution.compile();
        ArrayList<String> res = new ArrayList<>();

        for (int i = 0; (i < ngramsToPull); i++) {
            String c = compiled.next();
            res.add(c);
        }
        return res;
    }


    public static MorseCode.CharacterList readPrinted(TextGenerator gen, int count) {
        MorseCode.CharacterList res = new MorseCode.MutableCharacterList();
        int i = 0;
        while (gen.hasNext()) {
            final TextGenerator.TextPart textPart = gen.next();
            if (textPart.isPrinted()) {
                res.add(textPart.getChar());
            }

            if (++i == count) {
                gen.close();
            }
        }
        return res;
    }


    public static Map<MorseCode.CharacterData, Double> count(MorseCode.CharacterList res) {
        Map<MorseCode.CharacterData, Double> map = new HashMap<>();

        for (MorseCode.CharacterData c : res) {
            Double count = map.get(c);
            if (count == null) {
                count = 0.0d;
            }
            count += 1;
            map.put(c, count);
        }

        return map;
    }


    public static <T> Map<T, Double> count(Collection<T> res) {
        Map<T, Double> map = new HashMap<>();

        for (T c : res) {
            double count = map.getOrDefault(c, 0d);
            count += 1;
            map.put(c, count);
        }

        return map;
    }

    public static <T> Map<T, Integer> countInt(Collection<T> res) {
        Map<T, Integer> map = new HashMap<>();

        for (T c : res) {
            int count = map.getOrDefault(c, 0);
            count += 1;
            map.put(c, count);
        }

        return map;
    }


    public static <T> Map<T, Double> runMonteCarlo(Distribution.Drawable<T> sut) {
        return runMonteCarlo(sut, RUNS);
    }


    public static <T> Map<T, Double> runMonteCarlo(Distribution.Drawable<T> sut, int runs) {
        StringBuilder str = new StringBuilder();

        Map<T, Double> res = new HashMap<>();
        for (int i = 0; (i < runs); i++) {
            T event = sut.next();

            str.append(event.toString());

            Double old = res.get(event);
            if (old == null) {
                old = new Double(0);
            }
            old += 1;
            res.put(event, old);
        }

        previousCharacters = str.toString();
        return res;
    }


    public static <T> Map<Character, Double> runMonteCarlo(TextGenerator sut) {
        return runMonteCarlo(sut, RUNS);
    }


    public static <T> Map<Character, Double> runMonteCarlo(TextGenerator sut, int runs) {
        String res = TextTestUtils.pullString(sut, runs);

        final List<Character> chars = new ArrayList<>();
        for (char c : res.toCharArray()) {
            chars.add(c);
        }

        previousCharacters = res;
        return TextTestUtils.count(chars);
    }


    public static <T> Map<Character, Double> countChars(String res) {
        final List<Character> chars = new ArrayList<>();
        for (char c : res.toCharArray()) {
            chars.add(c);
        }

        previousCharacters = res;
        return TextTestUtils.count(chars);
    }


    public static <T> Map<Character, Integer> countCharsInt(String res) {
        final List<Character> chars = new ArrayList<>();
        for (char c : res.toCharArray()) {
            chars.add(c);
        }

        previousCharacters = res;
        return TextTestUtils.countInt(chars);
    }


    /**
     * Calculates faculty of n ("n!").
     *
     * @param n n
     * @return n!
     */
    public static BigInteger faculty(int n) {
        if (n == 0) {
            return BigInteger.ONE;
        } else if (n == 1) {
            return BigInteger.ONE;
        }

        BigInteger f = BigInteger.ONE;

        for (int i = 2; (i <= n); i++) {
            f = f.multiply(BigInteger.valueOf(i));
        }
        return f;
    }


    /**
     * Calculates n choose m, the binomial coefficient  .
     *
     * @param n n
     * @param m m
     * @return n choose m
     */
    public static BigInteger choose(int n, int m) {
        BigInteger numerator = faculty(n);
        BigInteger denominator = faculty(m).multiply(faculty(n - m));
        return numerator.divide(denominator);
    }


    static <T> int[][] getCountsTable(Map<T, Integer> test, Map<T, Integer> baseline) {
        int[][] x = new int[test.size() + baseline.size()][2];

        int esi = 0;
        for (Map.Entry<T, Integer> es : test.entrySet()) {
            x[esi][0] = es.getValue();
            x[esi][1] = baseline.getOrDefault(es.getKey(), 0);
            esi += 1;
        }
        Set<T> baselineNotInTest = new HashSet<>(baseline.keySet());
        baselineNotInTest.removeAll(test.keySet());
        for (T es : baselineNotInTest) {
            x[esi][0] = test.getOrDefault(es, 0);
            x[esi][1] = baseline.getOrDefault(es, 0);
            esi += 1;
        }
        return x;
    }


    /**
     * Calculates Fisher's exact test.
     * <p>
     * <pre>
     *           | c1 | c2 | .. | cn |
     *  ---------+----+----+----+----+
     *  test     |
     *  ------------------------------
     *  baseline |
     *  ------------------------------
     * </pre>
     *
     * @param test     counts of the test distribution
     * @param baseline counts of the baseline distribution
     * @param <T>      the class of the column headings (i.e. the values of the nominal variable)
     * @return p-value of some sorts
     */
    public static <T> double fishersExactTest(Map<T, Integer> test, Map<T, Integer> baseline) {
        final int decimals = 5;

        final int[][] x = getCountsTable(test, baseline);

        int upper = 0;
        int n = 0;
        BigInteger numerator = BigInteger.ONE;
        for (int i = 0; (i < x.length); i++) {
            final int a = x[i][0];
            final int c = x[i][1];
            numerator = numerator.multiply(choose(a + c, a));
            upper += a;
            n += a + c;
        }

        final BigInteger denominator = choose(n, upper);
        final BigDecimal numeratorBD = new BigDecimal(numerator);
        final BigDecimal denominatorBD = new BigDecimal(denominator);
        final BigDecimal p = numeratorBD.divide(denominatorBD, decimals, RoundingMode.HALF_EVEN);
        return p.doubleValue();
    }


    public static <T> double chisquareTest(Map<T, Integer> test, Map<T, Integer> baseline) {
        BigDecimal chiSquare = BigDecimal.ZERO;

        final int[][] x = getCountsTable(test, baseline);

        for (int i = 0; (i < x.length); i++) {
            BigDecimal numerator = BigDecimal.valueOf(x[i][0]).subtract(BigDecimal.valueOf(x[i][1])).pow(2);
            BigDecimal denominator = BigDecimal.valueOf(x[i][0]);
            BigDecimal xx = numerator.divide(denominator, 5, RoundingMode.HALF_EVEN);
            chiSquare = chiSquare.add(xx);
        }

        return 10.0d;
    }


    /// ///////////////////////////////////////////////////////////////////////////////////////////////
    //
    // G test

    public static final class GTestResult {
        public final BigDecimal g;

        public final int n;

        public final int df;


        private GTestResult(BigDecimal g, int n, int df) {
            this.g = g;
            this.n = n;
            this.df = df;
        }
    }


    /**
     * Calculates the G test statistics.
     *
     * @param test     the observed counts map from category to count
     * @param baseline the expected counts map from category to count
     * @param <T>      the type of the category variable
     * @return the G test statistics, ready to compare with the chi squared percentile.
     */
    public static <T> GTestResult gTest(Map<T, Integer> test, Map<T, Integer> baseline) {
        final int[][] counts = getCountsTable(test, baseline);
        return gTest(counts);
    }


    /**
     * Calculates the G test.
     * <p>
     * The counts array is changed by this method to comply with the test requirements.
     *
     * @param counts the counts array
     * @return test G test statistic
     */
    static GTestResult gTest(int[][] counts) {
        adjustScale(counts);
        fixZeros(counts);
        equalize(counts);

        int n = count(counts, 0);

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal numeratorSum = BigDecimal.ZERO;
        BigDecimal denominatorSum = BigDecimal.ZERO;
        for (int[] count : counts) {
            BigDecimal numerator = BigDecimal.valueOf(count[0]);
            BigDecimal denominator = BigDecimal.valueOf(count[1]);
            BigDecimal xx = numerator.divide(denominator, 5, RoundingMode.HALF_EVEN);
            BigDecimal lnx = ln(xx);
            sum = sum.add(numerator.multiply(lnx));
            numeratorSum = numeratorSum.add(numerator);
            denominatorSum = denominatorSum.add(denominator);
        }

        if (!numeratorSum.equals(denominatorSum)) {
            throw new IllegalArgumentException("Sums must be equal, but aren't: " + numeratorSum + " !=" + denominatorSum +
                    "!");
        }

        sum = sum.multiply(new BigDecimal("2.0"));

        return new GTestResult(sum, n, counts.length - 1);
    }


    /**
     * Makes sure we don't get division by zero when the expected values contains cells with value 0.
     *
     * @param counts the counts table
     */
    private static void fixZeros(int[][] counts) {
        for (int i = 0; (i < counts.length); i++) {
            if (counts[i][1] == 0) {
                counts[i][1] = 1;
            }
        }
    }


    private static <T> void fixZeros(Map<T, Integer> test, Map<T, Integer> baseline) {
        Map<T, Integer> merged = new HashMap<>();
        merged.putAll(test);
        merged.putAll(baseline);

        for (T key : merged.keySet()) {
            fixZeros(key, test);
            fixZeros(key, baseline);
        }
    }


    private static <T> void fixZeros(T key, Map<T, Integer> baseline) {
        if (!baseline.containsKey(key)) {
            baseline.put(key, 1);
        }
    }


    static void adjustScale(int[][] countsRaw) {
        final int totalTest = count(countsRaw, 0);
        final int totalBaseline = count(countsRaw, 1);

        if (totalTest > totalBaseline) {
            double factor = (double) totalTest / (double) totalBaseline;
            adjustScale(countsRaw, 1, factor);
        } else if (totalBaseline > totalTest) {
            double factor = (double) totalBaseline / (double) totalTest;
            adjustScale(countsRaw, 0, factor);
        }
    }


    static void equalize(int[][] countsRaw) {
        final int minCount = 1;
        int totalTest2 = count(countsRaw, 0);
        int totalBaseline2 = count(countsRaw, 1);

        Random r = new Random();
        while (totalTest2 > totalBaseline2) {
            int i = r.nextInt(countsRaw.length);
            if (countsRaw[i][0] > minCount) {
                countsRaw[i][0] -= 1;
                totalTest2 -= 1;
            }
        }

        while (totalBaseline2 > totalTest2) {
            int i = r.nextInt(countsRaw.length);
            if (countsRaw[i][1] > minCount) {
                countsRaw[i][1] -= 1;
                totalBaseline2 -= 1;
            }
        }
    }


    static void adjustScale(int[][] countsRaw, int row, double factor) {
        for (int i = 0; (i < countsRaw.length); i++) {
            countsRaw[i][row] *= factor;
        }
    }


    static int count(int[][] countsRaw, int row) {
        return Stream.of(countsRaw).map(tuple -> tuple[row]).reduce(0, (a, b) -> a + b);
    }


    private static int sumN(int[][] counts) {
        return count(counts, 0);
    }


    /**
     * Rejects or accepts the null hypothesis using the G test at the 1% level.
     *
     * @param test     the observed counts map from category to count
     * @param baseline the expected counts map from category to count
     * @param <T>      the type of the category variable
     * @return true, if the null hypothesis is accepted. Else false.
     */
    public static <T> boolean gTestAcceptNull(Map<T, Integer> test, Map<T, Integer> baseline) {
        GTestResult result = gTest(test, baseline);
        final int sum = result.n;
        final BigDecimal g = result.g;
        BigDecimal pQuantile = chiSquareQuantile("0.05", result.df);
        System.out.println("G-test statistics: " + g + " n: " + sum + " p-quantiles: " + pQuantile);
        return g.compareTo(pQuantile) < 0;
    }


    /**
     * Approximation of the chi square quartile function for p=0.01.
     * <p>
     * See  https://de.wikipedia.org/wiki/Chi-Quadrat-Verteilung#Quantilfunktion for values and formula.
     *
     * @param p  the p value
     * @param df degrees of freedom
     * @return the quartile
     *
     */
    public static BigDecimal chiSquareQuantile(String p, int df) {
        ChiSquareParms params = chiSquarePToParams.get(new BigDecimal(p));
        return chiSquareQuantileInternal(df, params.a, params.c, params.b);
    }


    private static final Map<BigDecimal, ChiSquareParms> chiSquarePToParams = createChiSquareParmsMap();


    private static Map<BigDecimal, ChiSquareParms> createChiSquareParmsMap() {
        return Map.of(
                new BigDecimal("0.005"), new ChiSquareParms("-3.643", "1.8947", "-2.14"), //
                new BigDecimal("0.01"), new ChiSquareParms("-3.298", "1.327", "-1.46"), //
                new BigDecimal("0.025"), new ChiSquareParms("-2.787", "0.6", "-0.69"), //
                new BigDecimal("0.05"), new ChiSquareParms("-2.34", "0.082", "-0.24"), //
                new BigDecimal("0.95"), new ChiSquareParms("2.34", "-0.15", "-0.4"), //
                new BigDecimal("0.975"), new ChiSquareParms("2.78", "0.43", "-0.4"), //
                new BigDecimal("0.99"), new ChiSquareParms("3.29", "1.3", "-0.3"), //
                new BigDecimal("0.995"), new ChiSquareParms("3.63", "2", "0") //
        );
    }


    private static BigDecimal chiSquareQuantileInternal(int df, BigDecimal a, BigDecimal c, BigDecimal b) {
        final BigDecimal nBD = new BigDecimal(df);
        final BigDecimal nsqrt = nBD.sqrt(MathContext.DECIMAL64);
        final BigDecimal sgnNsqrt = nsqrt.multiply(new BigDecimal(a.signum()));
        final BigDecimal bigSqrt = nBD.add(sgnNsqrt).sqrt(MathContext.DECIMAL64);
        final BigDecimal aSqrt = a.multiply(bigSqrt);
        final BigDecimal cn = c.divide(nBD, 5, RoundingMode.HALF_EVEN);

        return nBD.add(aSqrt).add(b).add(cn);
    }


    public static BigDecimal ln(BigDecimal x) {
        double h = 0.00000000001d;
        final double pow = Math.pow(x.doubleValue(), h);
        return BigDecimal.valueOf((pow - 1.0d) / h);
    }


    /**
     * Randomly select n characters from the given input string.
     *
     * @param input the input
     * @param n     how many characters to draw
     * @return the sampled string
     */
    public static String downsample(String input, int n) {
        StringBuilder b = new StringBuilder();
        int inputLen = input.length();


        Random r = new Random();
        for (int i = 0; (i < n); i++) {
            int x = r.nextInt(inputLen);
            String sample = input.substring(x, x + 1);
            b.append(sample);
        }
        return b.toString();
    }


    private static final class ChiSquareParms {
        private final BigDecimal a;
        private final BigDecimal b;
        private final BigDecimal c;


        public ChiSquareParms(String a, String b, String c) {
            this.a = new BigDecimal(a);
            this.b = new BigDecimal(b);
            this.c = new BigDecimal(c);
        }
    }
}
