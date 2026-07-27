package cn.caijiajia.collectionchannel.application.util;

import java.util.UUID;

/**
 * ZhongxinUtil
 *
 * @author shijianpeng
 */
public class ZhongxinUtil {

    public static String getBizSerial(){
        return UUID.randomUUID().toString();
    }

    public static String getDeductNo() {
        return UUID.randomUUID().toString().replace("-","");
    }
}
