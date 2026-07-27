package cn.caijiajia.themis.domain.law.approval;

import cn.caijiajia.themis.domain.system.FileInfoBO;
import lombok.Data;

import java.io.Serializable;

/**
 * LawSupplementEvidenceApprovalBO
 *
 * @author shijianpeng
 */
@Data
public class LawSupplementEvidenceApprovalBO implements Serializable {
    private static final long serialVersionUID = 4354542445521676815L;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 公司名称
     */
    private String companyName;
    /**
     * 债权主体
     */
    private String transferSubjectDesc;
    /**
     * 补充证据类型
     */
    private String evidenceTypeDesc;
    /**
     * 备注
     */
    private String remark;
    /**
     * 补充证据文件
     */
    private FileInfoBO file;
}
