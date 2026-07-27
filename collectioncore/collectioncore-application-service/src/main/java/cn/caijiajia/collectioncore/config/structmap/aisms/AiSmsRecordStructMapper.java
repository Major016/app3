package cn.caijiajia.collectioncore.config.structmap.aisms;

import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.resp.aisms.vo.AiSmsSessionDetailVo;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsRecord;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * 交互式短信流水映射类
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 16:04
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiSmsRecordStructMapper {

    /**
     * 短信流水响应类类转换
     * @param aiSmsRecord 短信记录
     * @return 短信流水响应类
     */
    public abstract AiSmsRecordListResp mapSmsRecordResp(AiSmsRecord aiSmsRecord);

    /**
     * 短信流水详细类转换
     * @param aiSmsRecord 短信记录
     * @return 短信流水详细响应类
     */
    public abstract AiSmsRecordDetailResp mapSmsRecordDetailResp(AiSmsRecord aiSmsRecord);

    /**
     * 会话流水详细类转换
     * @param aiSmsRecord 短信记录
     * @return 会话短信响应类
     */
    public abstract AiSmsSessionDetailVo mapSmsRecordSessionResp(AiSmsRecord aiSmsRecord);


}
