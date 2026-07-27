package cn.caijiajia.aresplus.domain.bo.caseinfo;

import lombok.Data;

/**
 * @author ：Vinson
 * @description: 下一案件结果
 * @date ：Created in 2023/12/14 16:23
 * @modified By：Vinson
 * @version: 1.0.0
 */

@Data
public class NextCasePoolResultBo {

    /**
     * 案件号
     */
    private String caseNumber;

    /**
     * 案件池用户ID
     */
    private String uid;

     /**
      * 停催状态 YES是 NO否
      */
    private String stopCollectionStatus;
}
