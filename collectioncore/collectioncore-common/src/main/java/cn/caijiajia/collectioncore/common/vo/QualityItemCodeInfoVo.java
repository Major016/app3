package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-03-01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityItemCodeInfoVo {

    private String illegalItemName;

    private String illegalLevel;

    private String classifyName;

    private String classifyCode;
}
