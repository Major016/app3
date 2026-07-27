package cn.caijiajia.collectionchannel.dto.vo.loan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * The type Tag vo.
 *
 * @author shijianpeng
 */
@Data
public class TagVO implements Serializable {
    private static final long serialVersionUID = 510606234028863796L;
    @ApiModelProperty("标签的key")
    private String tagsKey;
    @ApiModelProperty("标签名称")
    private String tagsName;
}
