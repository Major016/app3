package cn.fintecher.fplms.service.model.response;

import lombok.Data;

/**
 * @author kounn
 * @date 2021/9/29
 * @Description 一键多呼亿讯返回对象
 */

@Data
public class MultiCallResponse {

    private String result;

    private String description;

    private Integer campaignId;
}
