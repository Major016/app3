package cn.caijiajia.collectionchannel.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Collections;
import java.util.List;

/**
 * 分页
 *
 * @param <T> the type parameter
 * @author shijianpeng
 */
@ApiModel("分页响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class PageBaseResp<T> extends BaseResp {
    private static final long serialVersionUID = 5421710352918003748L;
    @ApiModelProperty("总数")
    private Long total;
    @ApiModelProperty("总页数")
    private Integer totalPage;
    @ApiModelProperty("页码")
    private Integer pageNum;
    @ApiModelProperty("每页大小")
    private Integer pageSize;
    @ApiModelProperty("数据")
    private List<T> data;

    /**
     * 初始化-空数据据
     */
    public void initEmptyPage() {
        this.total = 0L;
        this.totalPage = 0;
        this.pageNum = 1;
        this.pageSize = 20;
        this.data = Collections.emptyList();
    }

    /**
     * 计算总页数
     *
     * @throws ArithmeticException 如果int溢出，则抛出异常
     */
    public void calculateTotalPage() {
        if (this.total == null) {
            this.total = 0L;
        }
        if (this.pageSize == null) {
            this.pageSize = 20;
        }
        this.totalPage = Math.toIntExact(this.total / this.pageSize + 1);
    }

}

