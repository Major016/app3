package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.Date;

/**
 * 模版测试发起记录
 */
@Data
public class TmpltSendListResponse {

    private String ani;

    private String tspType;

    private String dnis;

    private Date createdAt;

    private String content;
}
