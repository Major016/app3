package cn.fintecher.fplms.service.utils;

import cn.fintecher.fplms.entity.domain.MsgNotice;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Object工具类
 * @Author: chenyuhu
 * @Date: 2021/9/7 15:15
 * @Description:
 */
public class ObjectUtils {

    /**
     * 判断对象中属性值是否全为空
     *
     * @param object
     * @return
     */
    public static boolean checkObjAllFieldsIsNull(Object object) {
        if (null == object) {
            return true;
        }
        try {
            for (Field field : object.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                if (field.get(object) != null && StringUtils.isNotBlank(field.get(object).toString())) {
                    return false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    /**
     * 根据用户ID对消息通知列表进行去重处理。
     *
     * @param list 需要处理的消息通知列表，列表中元素类型为MsgNotice。
     * @return 返回去重后的消息通知列表，确保同一个用户ID的消息只会出现一次。
     */
    public static List<MsgNotice> distinctByUid(List<MsgNotice> list) {
        List<MsgNotice> result = new ArrayList<>();
        if(CollectionUtils.isEmpty(list)){
            return result;
        }
        Map<Long,String> userMap = new HashMap<>();
        for (MsgNotice msgNotice : list) {
            if(StringUtils.isBlank(userMap.get(msgNotice.getUserId()))){
                userMap.put(msgNotice.getUserId(),"1");
                result.add(msgNotice);
            }
        }
        return result;
    }

    /**
     * 对象转String
     *
     * @param obj obj
     * @return String
     */
    public static String toString(Object obj) {
        if (obj == null) {
            return null;
        }
        return obj.toString();
    }
}
