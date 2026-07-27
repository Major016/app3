package cn.fintecher.fplms.common.utils;

import java.math.BigInteger;
import java.util.Calendar;

/**
 * @author Created by ChenChang on 2019/7/1.
 */
public class StringToLong {
//    public static void main(String[] args) {
//        String id = "101";
//        byte[] bytes = id.getBytes();
//        BigInteger bigInt = new BigInteger(bytes);
//        System.err.println(bigInt.longValue());
//        String id1 = "1852035022761042919920421041X";
//        byte[] bytes1 = id1.getBytes();
//        BigInteger bigInt1 = new BigInteger(bytes1);
//        System.err.println(bigInt1.longValue());
//        String id2 = "18522233333610429199204210441X";
//        byte[] bytes2 = id2.getBytes();
//        BigInteger bigInt2 = new BigInteger(bytes2);
//        System.err.println(bigInt2.longValue());
////        System.err.println(bigInt.toString());
////        System.err.println(id);
//
//    }

    public static Long covertStringToLong(String str) {
        byte[] bytes = str.getBytes();
        BigInteger bigInt = new BigInteger(bytes);
        //防止重复，添加毫秒
        return bigInt.longValue() + Calendar.getInstance().getTimeInMillis();
    }

    public static Long covertStringToLong2(String str) {
        byte[] bytes = str.getBytes();
        BigInteger bigInt = new BigInteger(bytes);
        //防止重复，添加毫秒
        return bigInt.longValue();
    }
}
