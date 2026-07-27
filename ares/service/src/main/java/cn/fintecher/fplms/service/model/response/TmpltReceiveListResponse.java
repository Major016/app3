package cn.fintecher.fplms.service.model.response;

import lombok.Data;

import java.util.Date;

/**
 * 模版测试接受记录
 */
@Data
public class TmpltReceiveListResponse {

    private String ani;

    private String dnis;

    private Date receiveDate;

    private String content;
}
