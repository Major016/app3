package cn.caijiajia.themis.dto.req.system;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SendEmailMsgReq
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class SendEmailMsgReq {
    /**
     * 消息模版绑定的trigger
     */
    private String trigger;

    /**
     * 多个用逗号隔开
     * 例子：xxx@yy.com,aaa@bb.com
     */
    private String email;

    /**
     * 发送邮件传：uid=0000-0000-0000-0000
     */
    private String uid;
    /**
     * 供应商名字
     */
    private String supplierName;
    /**
     * 文件名字
     */
    private String zipName;
    /**
     * 密码
     */
    private String password;
}
