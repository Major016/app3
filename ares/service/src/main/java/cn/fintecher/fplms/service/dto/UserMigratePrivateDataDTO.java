package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.entity.domain.MonthAllocatedRecord;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 离职递补用户数据迁移私有数据
 *
 * @author shijianpeng
 */
@Data
public class UserMigratePrivateDataDTO implements Serializable {
    private static final long serialVersionUID = 1151593791049704335L;
    /**
     * 源头用户月度分案记录
     */
    private List<MonthAllocatedRecord> sourceMonthAllocatedRecList;
    /**
     * 目标用户月度分案记录
     */
    private List<MonthAllocatedRecord> targetMonthAllocatedRecList;
}
