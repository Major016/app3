package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuxiang2640
 * @date 2022/10/25
 * description: 质检数据汇总实体
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class QualityResultAllData {

   /**
    * 质检结果概览
    */
   private CycleQualityResultResp cycleQualityResultResp;

   /**
    * 质检结果明细
    */
   private CycleQualityResultDetailResp cycleQualityResultDetailResp;

   /**
    * 命中的流程质检项
    */
   private ProcessQualityItemResp processQualityItemResp;






}
