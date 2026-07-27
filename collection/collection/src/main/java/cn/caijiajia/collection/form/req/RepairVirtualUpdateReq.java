package cn.caijiajia.collection.form.req;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author xun.wang
 * @description RepaitBatchListReq
 * @date 2021/3/10 上午11:02
 */
@Data
@NoArgsConstructor
public class RepairVirtualUpdateReq {

    @NotNull(message = "id不能为空")
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Length(max =50,message = "用户名过长")
    private String userName;//用户名	否
    @NotBlank(message = "用户姓名不能为空")
    @Length(max =50,message = "用户姓名过长")
    private String customName;//用户姓名	否

    @NotBlank(message = "虚拟号不能为空")
    private String virtualNo;//虚拟号码	否

    @NotBlank(message = "外显号不能为空")
    private String showNo;//外显号码	否


}
