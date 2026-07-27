package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplyAndReviewInfoVo {
    private ApplyRealInfoVo applyRealInfoVo; // 用户申请信息-实名信息
    private List<ApplyCardInfoVo> applyCardInfoVoList; // 用户申请信息-银行卡信息
    private ApplyExtraInfoVo applyExtraInfoVo; // 用户申请信息-其他信息
    private ReviewInfoVo reviewInfoVo; // 用户申请审核信息
    private List<ApplyTimeline> applyTimelineList; // 用户申请时间线列表
}
