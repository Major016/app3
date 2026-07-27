package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 云端手机号查询
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudMobileQueryPhoneReq {

    /**
     * uid
     */
    private String uid;

    /**
     * sha256手机号
     */
    private String sha256Phone;

}
