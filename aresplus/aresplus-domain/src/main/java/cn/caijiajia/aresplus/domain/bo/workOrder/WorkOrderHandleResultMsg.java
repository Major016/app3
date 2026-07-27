package cn.caijiajia.aresplus.domain.bo.workOrder;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * WorkOrderHandleResultMsg
 * @author shijianpeng
 */
@Data
public class WorkOrderHandleResultMsg implements Serializable {
    private static final long serialVersionUID = 3770793764260232013L;
    // 工单编号
    private String bpmNo;
    // “4-处理完成”/“3-超时过期”/“6-已作废”
    private Integer result;
    // 疑似黑产标记
    private String darkIndustryLabel;
    // 处理方式
    private String dealType;
    // 结案类型
    private String closureType;
    // 处理意见
    private String handleResult;
    // 有责原因
    private String responsibleCause;
    // 报备结案原因
    private String closeReason;
    // 资方非投诉件分类
    private String assetNotComplaintType;
    // 是否涉及9类文件
    private Integer involvesDocument9;
    // 首次联系时间
    private Date firstContactTime;
}
