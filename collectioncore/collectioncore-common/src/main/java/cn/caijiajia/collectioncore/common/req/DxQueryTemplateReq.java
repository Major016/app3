package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 该类用于构建查询模板的请求
 * 主要作用是封装了查询模板所需的信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DxQueryTemplateReq {

    /**
     * 账号
     */
    private String account;

    /**
     * 账号密码
     */
    private String pwd;

    /**
     * 当前时间
     */
    private String currentTimestamp;

    /**
     * 扩展参数
     */
    private String extraInfo;
}
