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
public class QualityOrderSelfParamVo {

    private String selfParamCode;

    private String selfParamName;

    private String selfParamValues;

    private String qualityOrderNo;

    private String selfParamType;

    private String enumName;
}
