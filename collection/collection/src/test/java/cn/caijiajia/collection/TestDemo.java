package cn.caijiajia.collection;

import cn.caijiajia.collection.util.DateUtils;

import static org.assertj.core.util.DateUtil.now;

/**
 * @Auther: changyong
 * @Date: 2021/2/3 11:40
 * @Description:
 */
public class TestDemo {

    public static void main(String[] args) {
        System.out.println(DateUtils.getTimeAtStartOfDay(now()));
        System.out.println(DateUtils.getTimeAtEndOfDay(now()));
    }

}
