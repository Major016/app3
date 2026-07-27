package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.StatementAccountPageReq;
import cn.caijiajia.collectionmeasure.dto.req.StatementAccountSumReq;
import cn.caijiajia.collectionmeasure.dto.resp.ReconciliationDetailResp;
import cn.caijiajia.collectionmeasure.dto.resp.StatementAccountInfoResp;
import cn.caijiajia.collectionmeasure.dto.resp.StatementAccountPageResp;
import cn.caijiajia.collectionmeasure.dto.resp.StatementInfoResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * StatementAccountConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StatementAccountConverter {

    /**
     * to ReconciliationDetailResp
     * @param statementAccountPageResp StatementAccountPageResp
     * @return ReconciliationDetailResp
     */
    ReconciliationDetailResp toReconciliationDetailResp(StatementAccountPageResp statementAccountPageResp);

    /**
     * to StatementAccountInfoResp
     * @param feeStatementAccountInfo StatementAccountPageResp
     * @return StatementAccountInfoResp
     */
    StatementAccountInfoResp toStatementAccountInfoResp(StatementAccountPageResp feeStatementAccountInfo);

    /**
     * to StatementAccountInfoResp
     * @param statementAccountPageResp StatementAccountPageResp
     * @return StatementInfoResp.StatementAccountInfo
     */
    StatementInfoResp.StatementAccountInfo toAccountInfo(StatementAccountPageResp statementAccountPageResp);

    /**
     * to StatementAccountSumReq
     * @param req StatementAccountPageReq
     * @return StatementAccountSumReq
     */
    StatementAccountSumReq toSumReq(StatementAccountPageReq req);
}
