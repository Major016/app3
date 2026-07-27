package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.themis.domain.enums.RepaymentRecordStatusEnum;
import cn.caijiajia.themis.domain.law.RepaymentRecordExportBO;
import cn.caijiajia.themis.dto.resp.law.LawRepaymentRecordResp;
import cn.caijiajia.themis.dto.resp.law.RepaymentRecordPageResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.RepaymentRecord;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * The interface Repayment record converter.
 *
 * @author andone1024
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RepaymentRecordConverter {


    /**
     * To repayment record page resp repayment record page resp.
     *
     * @param repaymentRecord the repayment record
     * @return the repayment record page resp
     */
    RepaymentRecordPageResp toRepaymentRecordPageResp(RepaymentRecord repaymentRecord);

    /**
     * repaymentRecord2LawRepaymentRecordResp
     *
     * @param repaymentRecord repaymentRecord
     * @return LawRepaymentRecordResp law repayment record resp
     */
    LawRepaymentRecordResp repaymentRecord2LawRepaymentRecordResp(RepaymentRecord repaymentRecord);

    /**
     * repaymentRecord2RepaymentRecordExportBo
     *
     * @param repaymentRecord repaymentRecord
     * @return RepaymentRecordExportBO
     */
    RepaymentRecordExportBO repaymentRecord2RepaymentRecordExportBo(RepaymentRecord repaymentRecord);

    /**
     * repaymentRecord2RepaymentRecordExportBo
     *
     * @param repaymentRecordList repaymentRecordList
     * @return RepaymentRecordExportBO
     */
    List<RepaymentRecordExportBO> repaymentRecord2RepaymentRecordExportBo(List<RepaymentRecord> repaymentRecordList);

    /**
     * Repayment record 2 law repayment record resp after.
     *
     * @param repaymentRecord        the repayment record
     * @param lawRepaymentRecordResp the law repayment record resp
     */
    @AfterMapping
    default void repaymentRecord2LawRepaymentRecordRespAfter(RepaymentRecord repaymentRecord, @MappingTarget LawRepaymentRecordResp lawRepaymentRecordResp) {
        lawRepaymentRecordResp.setPaidOffFlagDesc(CommonFlag.getDescByCode(lawRepaymentRecordResp.getPaidOffFlag()));
        lawRepaymentRecordResp.setStatusDesc(RepaymentRecordStatusEnum.getDescByCode(lawRepaymentRecordResp.getStatus()));
    }

    /**
     * repaymentRecord2RepaymentRecordExportBoAfter
     *
     * @param repaymentRecord         repaymentRecord
     * @param repaymentRecordExportBO repaymentRecordExportBO
     */
    @AfterMapping
    default void repaymentRecord2RepaymentRecordExportBoAfter(RepaymentRecord repaymentRecord, @MappingTarget RepaymentRecordExportBO repaymentRecordExportBO) {
        repaymentRecordExportBO.setPaidOffFlagDesc(CommonFlag.getDescByCode(repaymentRecord.getPaidOffFlag()));
        repaymentRecordExportBO.setStatusDesc(RepaymentRecordStatusEnum.getDescByCode(repaymentRecord.getStatus()));
    }
}
