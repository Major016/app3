package cn.caijiajia.themis.domain.asset;


import lombok.Data;

import java.util.Map;

/**
 * AssetCaseCheckBo
 */
@Data
public class AssetCaseCheckBo {

    private String orderNo;

    private String dpUid;

    private String dbUid;

    private String caseStatus;

    private String importCode;

    private String dbBatchNo;

    private String dpBatchNo;

    private Map<String, String> fieldMap;
}
