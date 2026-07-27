package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.domain.enums.ContractStatus;
import cn.caijiajia.themis.domain.enums.ContractType;
import cn.caijiajia.themis.dto.resp.law.LawContractInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.ContractInfo;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.Objects;

/**
 * The interface Law contract info converter.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/26
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawContractInfoConverter {

    /**
     * contractInfo2LawContractInfoResp
     *
     * @param contractInfo the contract info
     * @return LawContractInfoResp law contract info resp
     */
    LawContractInfoResp contractInfo2LawContractInfoResp(ContractInfo contractInfo);


    /**
     * s
     *
     * @param contractInfo        the contract info
     * @param lawContractInfoResp the law contract info resp
     */
    @AfterMapping
    default void contractInfo2LawContractInfoRespAfter(ContractInfo contractInfo, @MappingTarget LawContractInfoResp lawContractInfoResp){
        ContractStatus contractStatus = ContractStatus.getByName(contractInfo.getContractStatus());
        if(Objects.nonNull(contractStatus)){
            lawContractInfoResp.setContractStatus(contractStatus.getDesc());
        }
        ContractType contractType = ContractType.getByName(contractInfo.getContractType());
        if(Objects.nonNull(contractType)){
            lawContractInfoResp.setContractType(contractType.getDesc());
        }
    }

}
