package cn.caijiajia.collectionmeasure.application.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * 枚举工具类
 *
 * @author shijianpeng
 */
public class INameConvertEnumUtils {

    /**
     * 枚举转换
     *
     * @param clazz    clazz
     * @param enumName enumName
     * @param <T>      T
     * @return Enum<T>
     */
    public static <T extends Enum<T>> T convertToEnum(Class<T> clazz, String enumName) {
        if (StringUtils.isBlank(enumName)) {
            return null;
        }
        try {
            return Enum.valueOf(clazz, enumName.trim());
        } catch (Exception e) {
            return null;
        }
    }

}
