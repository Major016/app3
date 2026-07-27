package cn.caijiajia.collectionchannel.domain.bpo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * Bpo文件List
 *
 * @author shijianpeng
 */
@Data
public class BpoFileList implements Serializable {
    private static final long serialVersionUID = 7519612355716115796L;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 任务状态
     */
    private String status;
    /**
     * 操作人姓名
     */
    private String operatorName;
    /**
     * 操作开始时间
     */
    private Date startCreateAt;
    /**
     * 操作结束时间
     */
    private Date endCreateAt;
    /**
     * 页码
     */
    private Integer pageNum;
    /**
     * 每页大小
     */
    private Integer pageSize;
    /**
     * offset
     */
    private Integer offset;
    /**
     * 渠道编码
     */
    private String tenantCode;

    /**
     * 计算Offset
     */
    public void calculateOffset() {
        if (pageNum == null) {
            return;
        }
        if (pageSize == null) {
            return;
        }
        this.offset = (pageNum - 1) * pageSize;
    }
}
