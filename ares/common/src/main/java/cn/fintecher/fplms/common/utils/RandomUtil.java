package cn.fintecher.fplms.common.utils;

import java.util.Random;

/**
 * @author
 */
public class RandomUtil {
    public static final int NUM1 = 99999;
    public static final int NUM2 = 5000;
    static Random rnd = new Random();

//    public static String random6() {
//        Integer i = (int) (Math.random() * 1000000);
//        if (i < NUM1) {
//
//            i += 100000;
//        }
//
//        return i.toString();
//    }

//    public static void main(String[] args) {
//        long start = System.currentTimeMillis();
//        for (int i = 0; i < NUM2; i++) {
//            getRandomNumber(6);
//        }
//        long end = System.currentTimeMillis();
////        System.err.println("A time=" + (end - start) + " ms");
//        start = System.currentTimeMillis();
//        for (int i = 0; i < NUM2; i++) {
//            random6();
//        }
//        end = System.currentTimeMillis();
////        System.err.println("B time=" + (end - start) + " ms");
//
//    }
    /**
     * 逐位生成随机整数
     *
     * @param digCount 位数
     * @return
     */
    public static String getRandomNumber(int digCount) {
        StringBuilder sb = new StringBuilder(digCount);
        for (int i = 0; i < digCount; i++){
            sb.append((char) ('0' + rnd.nextInt(10)));
        }
        return sb.toString();
    }

    /**
     * 左对齐
     *
     * @param src
     * @param len
     * @param ch
     * @return
     */
    public static String padRight(String src, int len, char ch) {
        int diff = len - src.length();
        if (diff <= 0) {
            return src;
        }
        char[] charr = new char[len];
        System.arraycopy(src.toCharArray(), 0, charr, diff, src.length());
        for (int i = 0; i < diff; i++) {
            charr[i] = ch;
        }
        return new String(charr);
    }

    /**
     * 右对齐
     *
     * @param src
     * @param len
     * @param ch
     * @return
     */
    public static String padLeft(String src, int len, char ch) {
        int diff = len - src.length();
        if (diff <= 0) {
            return src;
        }

        char[] charr = new char[len];
        System.arraycopy(src.toCharArray(), 0, charr, 0, src.length());
        for (int i = src.length(); i < len; i++) {
            charr[i] = ch;
        }
        return new String(charr);
    }

}
