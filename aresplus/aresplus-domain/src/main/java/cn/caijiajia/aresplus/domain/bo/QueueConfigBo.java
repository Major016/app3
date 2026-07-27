package cn.caijiajia.aresplus.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Vinson
 * @Description 客群队列常量业务对象
 * @Date 2023/12/11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueConfigBo {

    /**
     * 队列常量编码
     */
    private int paramCode;

    /**
     * 队列常量名称
     */
    private String paramName;

    /**
     * 队列三级常量值(规则码)
     */
    private String paramValue;

    /**
     * 队列上级常量编码(队列编码)
     */
    private String parentParamCode;

}
