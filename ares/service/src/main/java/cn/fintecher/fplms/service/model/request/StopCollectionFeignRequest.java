package cn.fintecher.fplms.service.model.request;

import lombok.Data;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: StopCollectionFeignRequest
 *
 * @author: feiyang.duan
 * @date: 2022/12/9 11:02 AM
 * @description: 停催记录查询
 */
@Data
public class StopCollectionFeignRequest {

    /**
     * 客户uid
     */
    private String uid;

    /**
     * 停催类型
     */
    private String stopType;

    /**
     * 电话号码
     */
    private String contValue;
}
