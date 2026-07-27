package cn.caijiajia.collection.domain.batch;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvayaRecordExportBatch {

    private Integer id;
    
    private Date fromTime; // 下载完成时段-起始时间
    private Date toTime; // 下载完成时段-截止时间 
    
    @Default private Integer numTotal = 0; // 应当导出数
    @Default private Integer numSuccess = 0; // 实际导出数
    
    private String filePath; // 导出文件路径(目前为s3方式)
    private String sourceId; // 录音租户id(催收传统字段)
    private String jobType; // 作业类型

    private Date beginTime; // 开始时间
    private Date endTime; // 结束时间 
   
    @Default private String result = ThumbRuleEnum.DOWN.name(); // 导出结果

    @Default private Integer deletedFlag = 0;
    private Date deletedAt;

    private Date createdAt;
    private Date updatedAt;

}