package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ProductAdjustInfoReq {

    @NotEmpty(message = "uid不能为空")
    private String uid;
    @NotEmpty(message = "accountNo不能为空")
    private String accountNo;
    @NotNull(message = "productId不能为空")
    private Integer productId;
    @NotNull(message = "groupId不能为空")
    private Integer groupId;
    @NotEmpty(message = "batchNo不能为空")
    private String batchNo;

}
