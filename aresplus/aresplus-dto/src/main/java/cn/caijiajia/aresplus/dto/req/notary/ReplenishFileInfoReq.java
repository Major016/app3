package cn.caijiajia.aresplus.dto.req.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;

@Data
public class ReplenishFileInfoReq {

    @ApiModelProperty("businessNo")
    @NotBlank(message = "businessNo不能为空")
    private String businessNo;

}
