package cn.caijiajia.collectioncore.util;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExternalCallCompensationLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.repository.cycle.ExternalCallCompensationLogBORepository;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class CycleUtil {

    @Autowired
    private ExternalCallCompensationLogBORepository externalCallCompensationLogBORepository;

    public static <T> List<List<T>> splitBySize(List<T> list, int unitSize) {
        if (list == null || list.isEmpty() || unitSize < 1)
            return new ArrayList<>();

        int wholeSize = list.size();
        int groupNum = wholeSize / unitSize;
        List<List<T>> result = new ArrayList<>();

        for (int i = 0; i < groupNum; i++) {
            List<T> subList = list.subList(i * unitSize, (i + 1) * unitSize);
            result.add(subList);
        }

        if (unitSize * groupNum < wholeSize) {
            List<T> restList = list.subList(unitSize * groupNum, wholeSize);
            result.add(restList);
        }

        return result;
    }

    public void addExternalCallCompensationLog(String channel, String interfaceKey, String param, String beanName, String bizId) {
        ExternalCallCompensationLog externalCallCompensationLog = ExternalCallCompensationLog.builder()
                .channel(channel)
                .interfaceKey(interfaceKey)
                .param(param)
                .bizId(bizId)
                .compensationNum(0)
                .beanName(beanName)
                .build();
        Integer result = externalCallCompensationLogBORepository.add(externalCallCompensationLog);
        if (result <= 0) {
            log.error("addExternalCallCompensationLog error [{}]", JSON.toJSONString(externalCallCompensationLog));
        }
    }

    public static String toMobile(String mobile) {
        if (StringUtils.isBlank(mobile) || mobile.length() < 5) {
            return mobile;
        }
        // 182 ***
        return "*******" + mobile.substring(mobile.length() - 4, mobile.length());
    }

    public static String secondsToTime(int seconds) {
        if (seconds <= 0) {
            return "00:00:00";
        }
        int h = seconds / 3600;            //小时
        int m = (seconds % 3600) / 60;        //分钟
        int s = (seconds % 3600) % 60;        //秒
        StringBuilder hStr = new StringBuilder();
        StringBuilder mStr = new StringBuilder();
        StringBuilder sStr = new StringBuilder();
        if (h < 10) {
            hStr.append("0");
        }
        hStr.append(h);
        if (m < 10) {
            mStr.append("0");
        }
        mStr.append(m);
        if (s < 10) {
            sStr.append("0");
        }
        sStr.append(s);
        return hStr.append(":").append(mStr).append(":").append(sStr).toString();
    }

    /**
     * @param str
     * @function 判断输入的数据是否是大于等于零的整数
     */
    public static boolean isNumeric(String str) {
        for (int i = str.length(); --i >= 0; ) {
            if (!Character.isDigit(str.charAt(i))) {
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    public static PushQualityOrder getUpdateOrder(PushQualityOrder source) {
        PushQualityOrder updateOrder = new PushQualityOrder();
        updateOrder.setId(source.getId());
        updateOrder.setPushStatus(source.getPushStatus());
        updateOrder.setPushNum(source.getPushNum());
        return updateOrder;
    }





    //提取文本手机号
    public static String getPhoneNum(String text) {
        String regex = "[\\d]{11}";
        Pattern compile = Pattern.compile(regex);
        Matcher matcher = compile.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            result.append(",");
            result.append(matcher.group());
        }
        return result.toString().replaceFirst(",", "");
    }

}
