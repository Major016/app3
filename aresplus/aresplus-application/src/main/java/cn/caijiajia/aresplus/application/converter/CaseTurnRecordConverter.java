package cn.caijiajia.aresplus.application.converter;

/**
 * @author Vinson
 * @description: 这里是描述接口
 * @date 2023/12/12 19:15
 */

import cn.caijiajia.aresplus.domain.vo.synthesize.CaseTurnRecordVo;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseTurnHistoryResponse;
import cn.caijiajia.aresplus.dto.resp.synthesize.CaseTurnQueryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * CaseTurnRecordConverter
 * @desc
 * @author Vinson
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CaseTurnRecordConverter {

    /**
     * 将案例转交记录Vo转换为案例转交历史响应对象。
     *
     * @param caseTurnRecordVo 案例转交记录的Vo对象，包含转交的详细信息。
     * @return 返回一个案例转交历史响应对象，封装了转交记录的相关信息，供前端展示使用。
     */
    CaseTurnHistoryResponse toCaseTurnHistoryResponse(CaseTurnRecordVo caseTurnRecordVo);
    /**
     * 将案例转交记录列表转换为案例转交历史响应列表。
     *
     * @param caseTurnRecordVoList 案例转交记录列表，包含所有的转交记录信息。
     * @return 返回一个案例转交历史响应列表，每个响应对应一条转交记录的详细信息。
     */
    List<CaseTurnHistoryResponse> toCaseTurnHistoryResponseList(List<CaseTurnRecordVo> caseTurnRecordVoList);
    /**
     * 将案例流转记录列表转换为案例流转查询响应列表。
     *
     * @param caseTurnRecordList 案例流转记录列表，包含了一系列的案例流转信息。
     * @return 返回一个案例流转查询响应列表，每个响应包含了一个案例流转记录的详细信息。
     */
    List<CaseTurnQueryResponse> toCaseTurnQueryResponse(List<CaseTurnRecordVo> caseTurnRecordList);
}
