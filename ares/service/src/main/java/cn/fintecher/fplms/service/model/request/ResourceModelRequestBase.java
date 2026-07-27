package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ResourceType;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.managentment.QResource;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

/**
 * @ClassName ResourceModelResponse
 * @Description TODD
 * @Author fan.cheng
 * @Date 2019/12/19 13:05
 **/

@Data
public class ResourceModelRequestBase extends BaseCommonSearchRequest implements Serializable {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty(notes = "资源名称")
    private String name;
    @ApiModelProperty("类型")
    private ResourceType type;
    @ApiModelProperty("地址")
    private String url;
    @ApiModelProperty("图标")
    private String icon;
    @ApiModelProperty("排序")
    private Integer resoSort;
    @ApiModelProperty("父节点")
    private Long parentId;
    @ApiModelProperty("ID")
    private Long id;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QResource qResource = QResource.resource;
        if (Objects.nonNull(this.id)) {
            if (this.id == -1) {
                booleanBuilder.and(qResource.parent.isNull());
            } else {
                booleanBuilder.and(qResource.parent.eq(this.id));
            }
        }
        return booleanBuilder;
    }
}
