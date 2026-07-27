package cn.caijiajia.aresplus.dto.req.exam;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * ExamCreateReq
 *
 * @author shijianpeng
 */
@Data
public class ExamCreateReq implements Serializable {
    private static final long serialVersionUID = -1897782662792810963L;
    @ApiModelProperty(value = "选中用户Id列表", required = true)
    @Size(min = 1, message = "用户Id必填")
    private List<Long> userIdList = new ArrayList<>();
    @ApiModelProperty(value = "考试名称", required = true)
    @NotNull(message = "考试名称必填")
    private String name;
    @ApiModelProperty(value = "试卷编号", required = true)
    @NotNull(message = "试卷编号必填")
    private String paperNo;
    @ApiModelProperty(value = "考试有效期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireDate;
    @ApiModelProperty(value = "是否锁止账号:Y-是,N-否", required = true)
    @NotBlank(message = "是否锁止账号必填")
    private String lockAccount;

    @ApiModelProperty("代替userToken的用户类")
    private BaseUserModel userModel;
}