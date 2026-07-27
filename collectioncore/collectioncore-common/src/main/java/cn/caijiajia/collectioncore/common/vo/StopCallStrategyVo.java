package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StopCallStrategyVo {

    /**
     * 序号
     */
    public int serialNumber;

    /**
     * 电话码id
     */
    public String phoneCode;


    /**
     * 电话码释义
     */
    private String phoneCodeParaphrase;

    /**
     * 停呼类型
     */
    public String stopType;

}
