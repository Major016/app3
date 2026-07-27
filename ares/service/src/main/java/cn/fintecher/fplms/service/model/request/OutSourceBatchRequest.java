package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.entity.domain.QOutSourceBatchRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * @Author: chenyuhu
 * @Date: 2021/8/15 16:41
 * @Description:
 */
@Data
public class OutSourceBatchRequest {

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("公司code")
    private String companyCode;

    @ApiModelProperty("批次号集合")
    private List<String> batchNoList;

    @ApiModelProperty("公司code集合")
    private List<String> companyCodeList;

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("批次状态")
    private ApplyStatus status;

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("人工标识")
    private String manualFlag;

    @ApiModelProperty("委外到期日期")
    private Date entrustEndDateMin;

    @ApiModelProperty("委外到期日期")
    private Date entrustEndDateMax;

    @ApiModelProperty("审批时间")
    private Date approvalAtMin;

    @ApiModelProperty("审批时间")
    private Date approvalAtMax;

    @ApiModelProperty("委外文件状态")
    private String fileStatus;

    @ApiModelProperty("机构渠道")
    private String tenantCode;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QOutSourceBatchRecord batchRecord = QOutSourceBatchRecord.outSourceBatchRecord;
        if (CollectionUtils.isNotEmpty(batchNoList)) {
            queryBuilder.and(batchRecord.batchNo.in(this.batchNoList));
        }
        if (CollectionUtils.isNotEmpty(companyCodeList)) {
            queryBuilder.and(batchRecord.companyName.in(this.companyCodeList));
        }
        if (StringUtils.isNotBlank(batchNo)){
            queryBuilder.and(batchRecord.batchNo.in(this.batchNo.split(",")));
        }
        if (StringUtils.isNotBlank(companyCode)){
//            queryBuilder.and(batchRecord.companyCode.in(this.companyCode.split(",")));
            String[] split = companyCode.split(",");
            queryBuilder.and(batchRecord.companyName.contains(split[0]));
            if (split.length > 1) {
                for (int i = 1; i < split.length; i++) {
                    queryBuilder.or(batchRecord.companyName.contains(split[i]));
                }
            }
        }
        if (StringUtils.isNotBlank(companyName)){
            queryBuilder.and(batchRecord.companyName.like(companyName.concat("%")));
        }
        if (StringUtils.isNotBlank(handLevel)){
            queryBuilder.and(batchRecord.handLevel.eq(handLevel));
        }
        if (status!=null){
            queryBuilder.and(batchRecord.status.eq(status));
        }
        if (StringUtils.isNotBlank(manualFlag)){
            queryBuilder.and(batchRecord.manualFlag.like(manualFlag+"%"));
        }
        if (entrustEndDateMin!=null){
            queryBuilder.and(batchRecord.entrustEndDate.goe(entrustEndDateMin));
            queryBuilder.and(batchRecord.entrustEndDate.loe(entrustEndDateMax));
        }
        if (approvalAtMin!=null){
            queryBuilder.and(batchRecord.approvalAt.goe(approvalAtMin));
            queryBuilder.and(batchRecord.approvalAt.loe(approvalAtMax));
        }
        if (fileStatus!=null){
            queryBuilder.and(batchRecord.fileStatus.eq(fileStatus));
        }
        if (tenantCode!=null){
            queryBuilder.and(batchRecord.tenantCode.eq(tenantCode));
        }
        return queryBuilder;
    }
}
