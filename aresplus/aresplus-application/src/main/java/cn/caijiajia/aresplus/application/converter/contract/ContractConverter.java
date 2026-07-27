package cn.caijiajia.aresplus.application.converter.contract;

import cn.caijiajia.aresplus.dto.vo.contract.ContractVO;
import cn.caijiajia.aresplus.dto.vo.negotiate.NegotiateContractVO;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * ContractConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ContractConverter {

    /**
     * 将场景模板响应对象转换为合约视图对象。
     *
     * @param sceneTemplateResp 场景模板响应对象，包含场景模板的详细信息。
     * @return 返回转换后的合约视图对象，方便前端展示合约信息。
     */
    @Mapping(target = "contractName", source = "templateName")
    @Mapping(target = "contractCode", source = "templateCode")
    ContractVO toContractVO(SceneTemplateResp sceneTemplateResp);


    /**
     * toContractVOList
     *
     * @param sceneTemplateRespList sceneTemplateRespList
     * @return List<ContractVO>
     */
    List<ContractVO> toContractVOList(List<SceneTemplateResp> sceneTemplateRespList);
}
