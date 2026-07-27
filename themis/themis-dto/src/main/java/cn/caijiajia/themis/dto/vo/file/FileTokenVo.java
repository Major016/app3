package cn.caijiajia.themis.dto.vo.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * FileTokenVo
 *
 * @author shijianpeng
 */
@Data
public class FileTokenVo implements Serializable {
    private static final long serialVersionUID = 4843917989181541903L;
    @ApiModelProperty("文件IdEn")
    private String fileIdEn;
    @ApiModelProperty("token createTime")
    private Date createTime;
}
