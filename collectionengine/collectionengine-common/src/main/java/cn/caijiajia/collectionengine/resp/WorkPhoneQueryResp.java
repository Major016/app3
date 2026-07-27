package cn.caijiajia.collectionengine.resp;

import lombok.Data;

import java.util.List;

/**
 * 工作手机查询响应
 */
@Data
public class WorkPhoneQueryResp {

    /**
     * 数据
     */
    private List<SmsTemplateResp> data;

    /**
     * 总条数
     */
    private Long total;
}
