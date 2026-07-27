package cn.fintecher.fplms.common.utils;

import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;


import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * @author
 */
public class EnumUtil {
    /*
    private static final Logger LOGGER = LoggerFactory.getLogger(EnumUtil.class);

    public static void main(String[] args)  {
        StringBuilder stringBuilder = new StringBuilder();
        LOGGER.info(System.getProperty("user.dir"));
        try {
            File root = new File(System.getProperty("user.dir") + "/common/src/main/java/cn/fintecher/fplms/common/enums");
            for (String file : root.list()) {
                Class<?> onwClass = null;
                    onwClass = Class.forName("cn.fintecher.fplms.common.enums." + file.replace(".java", ""));
                for (Field field : onwClass.getFields()) {
                    if (Objects.nonNull(field.getAnnotation(ApiModelProperty.class))) {
                        String s = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, onwClass.getSimpleName()) + '.' + field.getName().toLowerCase();
                        stringBuilder.append(s);
                        stringBuilder.append("=");
                        stringBuilder.append(field.getAnnotation(ApiModelProperty.class).value() + "\n");
                    }
                }
            }
            File messageFile = new File(System.getProperty("user.dir") + "/service/common/src/main/resources/messages.properties");
            replace(messageFile, stringBuilder.toString());
            LOGGER.info("执行完成");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }*/

    private static void replace(File file, String message) {
        File oldFile = new File(file.getAbsolutePath() + ".bak");
        BufferedReader br;
        PrintWriter pw;
        try {
            file.renameTo(oldFile);
            FileInputStream fis = new FileInputStream(oldFile);
            InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
            br = new BufferedReader(isr);
            pw = new PrintWriter(file, "utf-8");
            StringBuilder line = null;
            boolean flag = false;
            String str;
            while ((str = br.readLine()) != null) {
                line = new StringBuilder(str);
                int i;
                if (flag) {
                    pw.println(line.toString());
                }
                i = line.indexOf("数据字典开始");
                if (i != -1) {
                    pw.println(line.toString());
                    pw.println(message);
                }
                i = line.indexOf("数据字典结束");
                if (i != -1) {
                    pw.println(line.toString());
                    flag = true;
                }
            }


            br.close();
            pw.close();
            if (oldFile.exists()) {
                Files.delete(Paths.get(file.getAbsolutePath() + ".bak"));
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    /**
     * 根据枚举类型名和枚举key 返回枚举
     *
     * @param enumName
     * @param key
     * @return
     */
    public static Enum<?> getEnumByKey(String enumName, String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        Class c = null;
        try {
            c = Class.forName("cn.fintecher.fplms.common.enums.".concat(enumName));
        } catch (Exception ex) {

        }
        if (Objects.isNull(c.getEnumConstants())) {
            return null;
        }
        for (Field field : c.getDeclaredFields()) {
            if (Objects.nonNull(field.getDeclaredAnnotation(ApiModelProperty.class)) && field.getName().equals(key)) {
                return Enum.valueOf(c, field.getName());
            }
        }
        return null;
    }

    /**
     * 根据枚举的中文名和枚举名 返回枚举
     *
     * @param enumName
     * @param name
     * @return
     */
    public static Enum<?> getEnumByString(String enumName, String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        Class c = null;
        try {
            c = Class.forName("cn.fintecher.fplms.common.enums.".concat(enumName));
        } catch (Exception ex) {

        }
        if (Objects.isNull(c.getEnumConstants())) {
            return null;
        }
        for (Field field : c.getDeclaredFields()) {
            if (Objects.nonNull(field.getDeclaredAnnotation(ApiModelProperty.class)) && field.getDeclaredAnnotation(ApiModelProperty.class).value().equals(name)) {
                return Enum.valueOf(c, field.getName());
            }
        }
        return null;
    }

    /**
     * 根据枚举的Key和枚举名 返回枚举的中文value
     *
     * @param enumName
     * @param name
     * @return
     */
    public static String getEnumValueByString(String enumName, String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        Class c = null;
        try {
            c = Class.forName("cn.fintecher.fplms.common.enums.".concat(enumName));
        } catch (Exception ex) {

        }
        if (Objects.isNull(c.getEnumConstants())) {
            return null;
        }
        for (Field field : c.getDeclaredFields()) {
            if (Objects.nonNull(field.getDeclaredAnnotation(ApiModelProperty.class)) && field.getName().equals(name)) {
                return field.getDeclaredAnnotation(ApiModelProperty.class).value();
            }
        }
        return null;
    }

    /**
     * 根据枚举返回枚举的中文
     *
     * @param tempEnum
     * @return
     */
    public static String getNameByEnum(Enum<?> tempEnum) {
        String result = null;

        Class<?> onwClass = null;
        try {
            onwClass = Class.forName("cn.fintecher.fplms.common.enums." + tempEnum.getClass().getSimpleName());

            for (Field field : onwClass.getFields()) {
                if (Objects.equals(field.getName(), tempEnum.name())) {
                    result = field.getAnnotation(ApiModelProperty.class).value();
                    break;
                }
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return result;
    }
}
