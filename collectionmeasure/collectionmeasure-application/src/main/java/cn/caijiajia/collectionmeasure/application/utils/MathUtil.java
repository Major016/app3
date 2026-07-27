package cn.caijiajia.collectionmeasure.application.utils;

import cn.caijiajia.collectionmeasure.domain.enums.IndexTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;

import java.util.Date;

/**
 * MathUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class MathUtil {

    /**
     * round
     *
     * @param value value
     * @param digit digit
     * @return double
     */
    public static double round(double value, int digit) {
        double multiplier = Math.pow(10, digit);
        return Math.round(value * multiplier) / multiplier;
    }

    /**
     * 根据类型，返回随机值
     *
     * @param indexTypeEnum 类型
     * @return Object
     */
    public static Object random(String indexTypeEnum) {
        IndexTypeEnum indexType = INameConvertEnumUtils.convertToEnum(IndexTypeEnum.class, indexTypeEnum);
        if (indexType == null) {
            log.info("indexType unKnown,indexTypeEnum:{}", indexTypeEnum);
            return null;
        }
        return random(indexType);
    }

    /**
     * 根据类型，返回随机值
     *
     * @param indexTypeEnum 类型
     * @return Object
     */
    public static Object random(IndexTypeEnum indexTypeEnum) {
        switch (indexTypeEnum) {
            case NUMBER:
                return RandomUtils.nextInt(1, 10000);
            case TEXT:
                return RandomStringUtils.randomAlphabetic(4);
            case DATE:
                return new Date();
            default:
                return null;
        }
    }

}
