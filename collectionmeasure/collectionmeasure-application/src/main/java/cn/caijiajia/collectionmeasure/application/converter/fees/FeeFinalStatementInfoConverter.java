package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.FinalStatementPageReq;
import cn.caijiajia.collectionmeasure.dto.req.FinalStatementSumReq;
import cn.caijiajia.collectionmeasure.dto.resp.FinalStatementPageResp;
import cn.caijiajia.collectionmeasure.dto.resp.StatementInfoResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * FeeFinalStatementInfoConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeFinalStatementInfoConverter {
    /**
     * to StatementBaseInfo
     * @param res FinalStatementPageResp
     * @return StatementInfoResp.StatementBaseInfo
     */
    StatementInfoResp.StatementBaseInfo toStatementBaseInfo(FinalStatementPageResp res);

    /**
     * to FinalStatementSumReq
     * @param req FinalStatementPageReq
     * @return FinalStatementSumReq
     */
    FinalStatementSumReq toFinalStatementSumReq(FinalStatementPageReq req);

}
