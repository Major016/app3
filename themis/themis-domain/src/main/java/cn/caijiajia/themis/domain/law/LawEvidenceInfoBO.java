package cn.caijiajia.themis.domain.law;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * LawEvidenceInfoBO
 *
 * @author shijianpeng
 */
@Data
public class LawEvidenceInfoBO implements Serializable {
    private static final long serialVersionUID = -6769387258689008311L;
    private Long id;
    private String companyCode;
    private String orderNo;
    private String uid;
    private String fileType;
    private String fileName;
    private String ossUrl;
    private String ossBukNam;
    @JsonFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS_SS)
    private Date dat;
    private String dpBatchNo;
    private String createdBy;
    private String updatedBy;
    private Date createdAt;
    private Date updatedAt;
}
