package cn.caijiajia.textengine.util;

import java.util.Objects;
import java.util.function.Function;

/**
 * 枚举对象的处理工具
 *
 * @author yaosongbing
 **/
public class EnumUtil {

    /**
     * 根据给定的值和转换函数，从枚举类中查找与值匹配的枚举常量。
     * 这个方法为泛型方法，支持任何实现了Enum接口的枚举类型。
     *
     * @param value          需要查找的值，可以是任何实现了equals方法的对象。
     * @param clazz          枚举类的Class对象，用于反射获取枚举常量。
     * @param valueExtractor 一个函数接口，用于从枚举常量中提取比较值。
     * @param <E>            枚举类型，必须扩展自Enum<E>。
     * @return 与给定值匹配的枚举常量 ，如果找不到则返回null。
     */
    public static <E extends Enum<E>> E of(Integer value, Class<E> clazz, Function<E, Integer> valueExtractor) {
        if (value == null) {
            return null;
        }
        for (E item : clazz.getEnumConstants()) {
            if (Objects.equals(value, valueExtractor.apply(item))) {
                return item;
            }
        }
        return null;
    }

    /**
     * 根据给定的值和转换函数，从枚举类中查找与值匹配的枚举常量。
     * 这个方法为泛型方法，支持任何实现了Enum接口的枚举类型。
     *
     * @param value          需要查找的值，可以是任何实现了equals方法的对象。
     * @param clazz          枚举类的Class对象，用于反射获取枚举常量。
     * @param valueExtractor 一个函数接口，用于从枚举常量中提取比较值。
     * @param <E>            枚举类型，必须扩展自Enum<E>。
     * @return 与给定值匹配的枚举常量 ，如果找不到则返回null。
     */
    public static <E extends Enum<E>> E of(Byte value, Class<E> clazz, Function<E, Byte> valueExtractor) {
        if (value == null) {
            return null;
        }
        for (E item : clazz.getEnumConstants()) {
            if (Objects.equals(value, valueExtractor.apply(item))) {
                return item;
            }
        }
        return null;
    }

    /**
     * 根据给定的值和转换函数，从枚举类中查找与值匹配的枚举常量。
     * 这个方法为泛型方法，支持任何实现了Enum接口的枚举类型。
     *
     * @param value          需要查找的值，可以是任何实现了equals方法的对象。
     * @param clazz          枚举类的Class对象，用于反射获取枚举常量。
     * @param valueExtractor 一个函数接口，用于从枚举常量中提取比较值。
     * @param <E>            枚举类型，必须扩展自Enum<E>。
     * @return 与给定值匹配的枚举常量 ，如果找不到则返回null。
     */
    public static <E extends Enum<E>> E of(String value, Class<E> clazz, Function<E, String> valueExtractor) {
        if (value == null) {
            return null;
        }
        for (E item : clazz.getEnumConstants()) {
            if (Objects.equals(value, valueExtractor.apply(item))) {
                return item;
            }
        }
        return null;
    }
}
