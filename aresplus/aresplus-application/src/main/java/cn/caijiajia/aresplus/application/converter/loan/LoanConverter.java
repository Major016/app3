package cn.caijiajia.aresplus.application.converter.loan;

import cn.caijiajia.aresplus.dto.vo.loan.LoanVO;
import cn.caijiajia.aresplus.dto.vo.loan.TagVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcLoanInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * LoanConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LoanConverter {

    /**
     * toLoanVo
     *
     * @param plcLoanInfo plcLoanInfo
     * @return LoanVO
     */
    @Mapping(source = "orderStatus", target = "orderStatusDesc")
    LoanVO toLoanVo(PlcLoanInfo plcLoanInfo);

    /**
     * toLoanVo
     *
     * @param source source
     * @return LoanVO
     */
    @Mapping(target = "principal", ignore = true)
    @Mapping(target = "interest", ignore = true)
    @Mapping(target = "warrantyFee", ignore = true)
    @Mapping(target = "lateFee", ignore = true)
    @Mapping(target = "amcFee", ignore = true)
    @Mapping(target = "fee", ignore = true)
    @Mapping(target = "leftAmount", ignore = true)
    LoanVO toLoanVo(cn.caijiajia.collectionchannel.dto.vo.loan.LoanVO source);

    /**
     * toTag
     *
     * @param tags tags
     * @return List<TagVO>
     */
    List<TagVO> toTag(List<cn.caijiajia.collectionchannel.dto.vo.loan.TagVO> tags);

}
