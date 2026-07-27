package cn.fintecher.fplms.service.service.casedistribute.allotv2.model;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import lombok.Data;

import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AllotOutputDTO
 *
 * @author: feiyang.duan
 * @date: 2022/8/29 10:07 PM
 * @description: 案件分配输出
 */
@Data
public class AllotOutputDTO {

    /**
     * 被分配者
     */
    private Long beAllot;

    /**
     * 分配结果
     */
    private List<CaseInfo> allotResult;

}
