package cn.caijiajia.collectionchannel.dto.resp.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 获取补全数据响应
 *
 * @author wuqihao
 */
@ApiModel("获取补全数据响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairResultQueryResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("响应码")
    private String code;

    @ApiModelProperty("响应消息")
    private String msg;

    @ApiModelProperty("补全数据列表")
    private List<RepairResultDataItem> data;

    /**
     * 顶层查询接口是否调用成功
     */
    public boolean isQuerySuccess() {
        return "000".equals(code);
    }

    /**
     * 是否存在修复成功记录
     * @return 是否
     */
    public boolean hasSuccessfulItem() {
        return !getSuccessfulItems().isEmpty();
    }

    /**
     * 是否存在修复失败记录
     * @return 是否
     */
    public boolean hasFailedItem() {
        return !getFailedItems().isEmpty();
    }

    /**
     * 获取第一条记录（当前业务一个批次只送一个人）
     */
    public RepairResultDataItem getFirstItem() {
        if (data == null || data.isEmpty()) {
            return null;
        }
        return data.get(0);
    }

    /**
     * 是否处理中（需要继续轮询）
     * 00001 = 待修复，请等待
     * 00002 = 修复中，请等待
     */
    public boolean isInProgress() {
        return "00001".equals(code) || "00002".equals(code);
    }

    /**
     * 是否可重试
     */
    public boolean isRetryable() {
        return "005".equals(code) || isInProgress();
    }

    /**
     * 是否为非重试错误
     */
    public boolean isNonRetryableError() {
        return "002".equals(code) || "003".equals(code) || "004".equals(code) ||
               "010".equals(code) || "00130".equals(code) || "524".equals(code) ||
               "701".equals(code) || "702".equals(code);
    }

    /**
     * 获取成功的记录
     */
    public List<RepairResultDataItem> getSuccessfulItems() {
        if (data == null || data.isEmpty()) {
            return Collections.emptyList();
        }
        return data.stream()
                .filter(RepairResultDataItem::isSuccess)
                .collect(Collectors.toList());
    }

    /**
     * 获取失败的记录
     */
    public List<RepairResultDataItem> getFailedItems() {
        if (data == null || data.isEmpty()) {
            return Collections.emptyList();
        }
        return data.stream()
                .filter(RepairResultDataItem::isFail)
                .collect(Collectors.toList());
    }
}
