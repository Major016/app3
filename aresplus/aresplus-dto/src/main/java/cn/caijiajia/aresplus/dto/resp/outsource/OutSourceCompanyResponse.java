package cn.caijiajia.aresplus.dto.resp.outsource;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * OutSourceCompanyResponse
 *
 * @author shijianpeng
 */
@Data
public class OutSourceCompanyResponse implements Serializable {
    private static final long serialVersionUID = -943658711536841016L;
    private Long id;
    private String companyName;
    private String companyCode;
    private String companyStatus;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date startWork;
    private String handLevel;
    private String remark;
    private Long deptId;
    private String deptName;
    private String deptCode;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date contractDate;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date contractDueDate;
    private String sftpHost;
    private String sftpPort;
    private String sftpAccount;
    private String sftpPath;
    private String sftpPassword;
    private Byte archive;
    private String caseFile;
    private String orderFile;
    private String followupFlag;
}
