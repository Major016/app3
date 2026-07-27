package cn.caijiajia.collection.bo;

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
public class CollectionTaskBatchBeginTaskBo {

    //任务开始时间
    private Date startDate;

}
