package cn.caijiajia.collection.configuration;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/10 09:24
 * @Description: 外包案件推送配置 ，在摩卡做配置信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReminderTaskConf {

    //处理数据并发线程数
    private  Integer threadNum = 10;

    //处理数据分页数，即分页查询t_collection_task的size大小
    private  Integer traTaskAmq2ColLimit = 100;

    // 上传数据大小
    private  Integer uploadLimit = 100;

    // 更新数据大小
    private  Integer updateLimit = 100;

    private  Integer timeOut=100000;

    private Map<String, OutSourceConf> outSourceConfMap = Maps.newHashMap();

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class OutSourceConf {

        // 选用的委外id
        private String sourceId;

        private String clazz;

        // 开关，是否开启，默认关闭
        private boolean opening = false;

        //查询t_collection_task的条件queue_id的值
        private Long queueId;

        //过期时间，粒度小时计算
        private Integer overdueHour = 10;

        // 催收天数
        private Integer planDays = 4;

        //查询t_collection_task的条件，now往前推几个小时范围内的
        private Integer minusHour;

        // 腾讯云PRODUCT_CD
        private String productCd = "SHHB";

        //模版 编号
        private Long templateId;

        // 策略id
        private Long groupId;

        // 推送时间
        private String stopMsgTime;

        //是否推送联系人姓名
        private boolean uploadConcatName = false;

        private String baiRongSpecialCaseName;//专案名称
        private Integer baiRongSourceCompanyId;//案源机构
        private String baiRongStrategyNumber;//策略编号
        private String baiRongModelNumber;//模版编号
        // 策略code
        private String strategyCode;
        // 推送时间
        private String endTime;

        // 案件源
        private String caseSource;

        // 规则码
        private List<String> ruleCodes;

    }

}
