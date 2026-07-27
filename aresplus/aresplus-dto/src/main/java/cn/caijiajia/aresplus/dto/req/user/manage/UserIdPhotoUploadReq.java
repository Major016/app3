package cn.caijiajia.aresplus.dto.req.user.manage;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 用户证件照保存【新增or更新】请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "用户证件照保存【新增or更新】请求")
@Data
public class UserIdPhotoUploadReq implements Serializable {
    private static final long serialVersionUID = -518264479116581214L;
    @ApiModelProperty(value = "用户Id")
    @NotNull(message = "用户Id不为空")
    private Long id;
    @ApiModelProperty(value = "证件照")
    @NotNull(message = "证件照不为空")
    private FileInfo idPhotoFile;
}
