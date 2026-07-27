package cn.fintecher.fplms.service.model.response;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.fintecher.fplms.service.model.ApplyContentModel;
import cn.fintecher.fplms.service.model.ApplyFlowModel;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 审批申请详情
 *
 * @author shijianpneg
 */
@Data
public class ApplyDetailResponse<T> implements Serializable {
    private static final long serialVersionUID = -6257680809481340675L;
    @ApiModelProperty(value = "申请号")
    private String applyNo;
    @ApiModelProperty(value = "审批类型")
    private String applyCategory;
    @ApiModelProperty(value = "申请人")
    private String applyRealName;
    @ApiModelProperty(value = "申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    @ApiModelProperty(value = "申请内容[旧]")
    private ApplyContentModel applyContent;
    @ApiModelProperty("申请原因")
    private String applyDescription;
    @ApiModelProperty(notes = "附件：文件信息")
    private List<FileInfo> files;
    @ApiModelProperty(value = "审批流程")
    private List<ApplyFlowModel> applyFlows;
    @ApiModelProperty(value = "组织机构")
    private String applyUserDynamicDeptName;
    /**
     * 业务数据
     */
    @ApiModelProperty(value = "申请内容[新]")
    private T data;
}
