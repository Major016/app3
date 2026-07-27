package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 奥创手机联系人请求参数
 *
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AoChuangContactReq {

    /**
     * 导入前是否清空当前联系人列表
     */
    private boolean clearContact;

    /**
     * 联系人列表
     */
    private List<Contact> contacts;

    /**
     * 设备Id
     */
    private String deviceId;

    /**
     * 手机号是否加密
     */
    private boolean encryptPhone;

}
