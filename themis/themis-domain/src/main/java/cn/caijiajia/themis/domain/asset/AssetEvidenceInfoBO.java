package cn.caijiajia.themis.domain.asset;

import cn.caijiajia.themis.domain.constant.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * LawEvidenceInfoBO
 *
 * @author qiumingli3368
 */
@Data
public class AssetEvidenceInfoBO implements Serializable {
    private static final long serialVersionUID = -6769387258689008211L;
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
