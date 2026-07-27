package cn.caijiajia.themis.dto.resp.law;

import cn.caijiajia.themis.dto.vo.system.DictVO;
import com.alibaba.excel.annotation.format.NumberFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 法诉案件分配统计响应
 * 返回待分配案件的统计信息,包括UID总数、案件总数、委案总金额等
 *
 * @author shijianpeng
 * @date 2026-02-03
 */
@Data
public class LawCaseAllotCountResp {
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("客户数")
    private Integer uidCount;
    @ApiModelProperty("案件笔数")
    private Integer caseCount;
    @ApiModelProperty("委案金额（单位:元）：剩余未还总额")
    @NumberFormat("##.00")
    private double lftUnpaidAmt;
    @ApiModelProperty("分案方式")
    private List<DictVO> allotTypes;
}