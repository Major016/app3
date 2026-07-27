package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.LiableStaffNameVo;
import cn.caijiajia.collectioncore.common.vo.QualityStaffNameVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wdy
 * @date 2022-03-11
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityStaffNameResp {

   private List<QualityStaffNameVo> qualityStaffNameVos;

   private List<LiableStaffNameVo> liableStaffNames;
}
