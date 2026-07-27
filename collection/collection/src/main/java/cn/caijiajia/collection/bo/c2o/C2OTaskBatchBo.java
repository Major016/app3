package cn.caijiajia.collection.bo.c2o;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:11
 * @Description: 外包催收推送任务开启参数 pipline会存储到对应pipeline_task表中
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class C2OTaskBatchBo {

    /**
     * 任务执行时间
      */
    private Date executeDate;

    // 批次号
    private String batchNo;

    // 处理数量
    private Integer count;

    // 各种外包推送配置
    private String outSourceId;

    // 马上返回任务编码
    private String taskCode;

    // 策略code
    private String strategyCode;

    // 案件源
    private String caseSource;

    // 规则码
    private List<String> ruleCodes;

    // 拨打轮次
    private Long callRound;


}
