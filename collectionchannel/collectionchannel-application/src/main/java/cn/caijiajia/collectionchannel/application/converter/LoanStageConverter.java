package cn.caijiajia.collectionchannel.application.converter;

import cn.caijiajia.collectionchannel.application.service.loan.shuhe.feginclient.vo.LendStagePlanVO;
import cn.caijiajia.collectionchannel.dto.vo.loan.LoanStageVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * LoanStageConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LoanStageConverter {

    /**
     * 转化
     *
     * @param lendStagePlanVo lendStagePlanVo
     * @return LoanStageVO LoanStageVO
     */
    LoanStageVO lendStageVoToLoanStageVo(LendStagePlanVO lendStagePlanVo);

    /**
     * 转化
     *
     * @param lendStagePlanVoList lendStagePlanVoList
     * @return List<LoanStageVO> List<LoanStageVO>
     */
    List<LoanStageVO> lendStageVoListToLoanStageVoList(List<LendStagePlanVO> lendStagePlanVoList);

}


