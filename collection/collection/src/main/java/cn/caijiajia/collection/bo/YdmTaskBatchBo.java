package cn.caijiajia.collection.bo;

import cn.caijiajia.collection.configuration.YdmParamConf;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: changyong
 * @Date: 2018/5/8 上午9:11
 * @Description: 云电猫任务开启参数 pipline会存储到对应pipeline_task表中
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YdmTaskBatchBo {

    /**
     * 任务执行时间，哪一天
      */
    private Date executeDate;

    // 任务开始执行时间
    private Date startDate;

    // 批次号
    private String batchToken;

    // 处理数量
    private Integer count;

    // 多云电猫配置
    private YdmParamConf.YdmQueueConf ydmQueueConf;

}
