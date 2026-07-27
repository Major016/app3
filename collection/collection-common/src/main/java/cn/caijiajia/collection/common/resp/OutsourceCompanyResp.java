package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OutsourceCompanyResp {
    private Long id;
    private String email; // 邮箱
    private String orgCode; // 组织代号
    private String orgName; // 组织名称
    private String unitCode; // 机构代号
    private String unitName; // 机构名称
    private Date createdDate; // 创建时间
    private Date lastModifiedDate; // 修改时间
}
