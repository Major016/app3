package cn.caijiajia.collectionengine.converter;

import cn.caijiajia.collectionengine.domain.collectionengine.AiListStrategyLog;
import cn.caijiajia.collectionengine.req.AiNoticeStrategyReq;
import cn.caijiajia.collectionengine.resp.AiNoticeStrategyResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * AiSrategyConverter
 *
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AiStrategyConverter {

    /**
     * AiNoticeStrategyReq 转换 AiListStrategyLog
     * @param req AiNoticeStrategyReq
     * @return AiListStrategyLog
     */
    AiListStrategyLog toAiListStrategyLog(AiNoticeStrategyReq req);

//    /**
//     * AiNoticeStrategyReq 转换 AiNoticeStrategyResp
//     * @param req
//     * @return
//     */
//    AiNoticeStrategyResp toAiNoticeStrategyResp(AiNoticeStrategyReq req);
}
