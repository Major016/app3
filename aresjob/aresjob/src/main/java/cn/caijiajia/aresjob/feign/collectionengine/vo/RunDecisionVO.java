package cn.caijiajia.aresjob.feign.collectionengine.vo;

import lombok.Data;

import java.util.Map;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: RunDecisionVO
 *
 * @author: feiyang.duan
 * @date: 2022/11/9 9:01 PM
 * @description: 分案结果vo
 */
@Data
public class RunDecisionVO {
    private Integer code;
    private String message;
    private String bizSerial;
    private Map<String, Object> facts;
}
