package cn.caijiajia.aresplus.domain.bo.preson;

import lombok.Data;

import java.io.Serializable;

/**
 * PersonApprovalSensitiveDataBo
 *
 * @author shijianpeng
 */
@Data
public class PersonApprovalSensitiveDataBo implements Serializable {
    private static final long serialVersionUID = -2022439016268708005L;
    /**
     * 电话号码
     */
    private String contValue;
}
