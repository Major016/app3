package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-03-03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BpmDataResp {

    private String ZJDLSH;

    private String ZRR_ID;

    private String ZRR_NAME;

    private String ZJX_NAME;

    private String ZJX_CODE;

    private String CSWGX_CODE;

    private String CSWGX_NAME;

    private String YWCJ_CODE;

    private String YWCJ_NAME;

    private String ZJXQ;

    private String CSJD;

    private String TSLY;

    private String NCJBZC;
}
