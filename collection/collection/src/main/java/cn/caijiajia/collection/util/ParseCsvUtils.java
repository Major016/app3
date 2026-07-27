package cn.caijiajia.collection.util;

import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import com.csvreader.CsvReader;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
@Slf4j
public class ParseCsvUtils {

    /**
     * 将csv的读取内容转换为具体对象的变量属性值
     *
     * @param o
     * @param csvReader
     * @throws Exception
     */
    public static void setAllFieldValue(Object o, CsvReader csvReader, Map<String, String> parserMap) throws Exception {
        Set<String> set = parserMap.keySet();
        Iterator<String> i = set.iterator();
        Map nameTypeMap = getAllFiled(o.getClass());

        while (i.hasNext()) {
            String colName = i.next();
            String value = csvReader.get(colName);
            String setName = "set" + CommonUtils.firstUpper(parserMap.get(colName));
            try {
                Method setMethod = o.getClass().getDeclaredMethod(setName, (Class<?>) nameTypeMap.get(parserMap.get(colName)));
                if (null != value) {
                    setMethod.invoke(o, parseFieldValue(value, nameTypeMap.get(parserMap.get(colName))));
                }
            } catch (Exception e) {
                log.warn("属性不存在" + colName, e);
            }
        }
    }

    /**
     * 获得类的所有属性及其类型
     *
     * @param clazz
     * @return
     */
    private static Map<String, java.lang.Class> getAllFiled(Class<?> clazz) {
        Field[] fields = clazz.getDeclaredFields();
        Map<String, java.lang.Class> infoMap = Maps.newHashMap();

        for (int i = 0; i < fields.length; i++) {
            infoMap.put(fields[i].getName(), fields[i].getType());
        }
        return infoMap;
    }

    /**
     * 类型转换
     *
     * @param value
     * @param o
     * @return
     */
    public static Object parseFieldValue(String value, Object o) {
        try {
            if (o.equals(Integer.class)) {
                if (StringUtils.isBlank(value)) {
                    return null;
                }
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    log.warn(ErrorResponseConstants.CONVERT_ERROR, e);
                    return null;
                }

            }
            if (o.equals(Date.class)) {
                SimpleDateFormat sdf = new SimpleDateFormat(CollectionConstants.SIMPLE_FORMAT_DATETIME);
                try {
                    if (StringUtils.isBlank(value)) {
                        return null;
                    }
                    return sdf.parse(value);
                } catch (ParseException e) {
//                    log.warn(ErrorResponseConstants.FILE_PARSE_ERROR, e);
                    try {
                        Long l = Long.parseLong(value);
                        return new Date(l);
                    } catch (NumberFormatException e1) {
                        try {
                            SimpleDateFormat sdf1 = new SimpleDateFormat(CollectionConstants.CUIJI_FORMAT_DATETIME);
                            return sdf1.parse(value);
                        } catch (Exception e2) {
                        }
                    }
                }
                return null;
            }
            if (o.equals(BigDecimal.class)) {
                try {
                    return new BigDecimal(value);
                } catch (Exception e) {
                    log.warn(ErrorResponseConstants.CONVERT_ERROR, e);
                    return new BigDecimal(0);
                }
            }
            return value;
        } catch (Exception e) {
            log.warn(ErrorResponseConstants.CONVERT_ERROR, e);
        }

        return value;
    }
}
