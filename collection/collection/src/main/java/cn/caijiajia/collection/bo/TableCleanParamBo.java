package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TableCleanParamBo {
    /**
     * 表名
     */
    private String tableName;

    /**
     * 依据的时间字段
     */
    private String timeColumn;

    /**
     * 距今多久前的数据需要清理
     */
    private Integer backOffDays;

    /**
     * 批次数量限制
     */
    private Integer batchLimit;

    /**
     * 是否需要迁移, 为true则需要另起新表迁移老数据, 为false只需清理数据
     */
    private boolean migrateFlag;

    /**
     * 是否通过关表查询待清理范围
     */
    private boolean byRelativeTable;

    /**
     * 关联表
     */
    private String relativeTableName;

    /**
     * 关联索引字段
     */
    private String relativeIndexColumn;
}
