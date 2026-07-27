package cn.fintecher.fplms.common.utils;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * beancopy工具类
 * @description:
 * @author: dqt
 * @date: 2019/12/10 13:58
 */
@Slf4j
public class MyBeanUtil {
    /**
     * 将entityList转换成modelList
     *
     * @param fromList
     * @param tClass
     * @param <F>
     * @param <T>
     * @return
     */
    public static <F, T> List<T> entityListToModelList(List<F> fromList, Class<T> tClass) {
        if (fromList.isEmpty() || fromList.size() == 0 ) {
            return new ArrayList<>();
        }
        List<T> tList = new ArrayList<>();
        for (F f : fromList) {
            T t = entityToModel(f, tClass);
            tList.add(t);
        }
        return tList;
    }

    public static <F, T> T entityToModel(F entity, Class<T> modelClass) {
        Object model = null;
        if (entity == null || modelClass == null) {
            return null;
        }

        try {
            model = modelClass.newInstance();
        } catch (Exception e) {
            log.error("beanCopy失败！"+e.getMessage());
        }
        BeanUtils.copyProperties(entity, model);
        return (T) model;
    }
}



