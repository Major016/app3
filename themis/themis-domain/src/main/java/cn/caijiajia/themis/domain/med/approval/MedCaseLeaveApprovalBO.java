package cn.caijiajia.themis.domain.med.approval;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 调解-留案审批-数据
 *
 * @author shijianpeng
 */
@Data
public class MedCaseLeaveApprovalBO implements Serializable {
    private static final long serialVersionUID = 3903911517329945822L;
    // 页面展示用
    /**
     * 案件总数
     */
    private Integer caseCount;
    /**
     * 申请调解总金额，单位元
     */
    private String sumAmount;
    /**
     * 调解截至日期,格式yyyy-MM-dd
     */
    @JsonFormat(pattern = Constants.YYYY_MM_DD)
    private Date medExpiryDate;
    /**
     * 调解留案日期-描述
     */
    @JsonFormat(pattern = Constants.YYYY_MM_DD)
    private Date medLeaveDateDesc;
    /**
     * 留案说明
     */
    private String reason;
    /**
     * 申请留案案件
     */
    private List<MedCaseLeaveBO> cases;
}