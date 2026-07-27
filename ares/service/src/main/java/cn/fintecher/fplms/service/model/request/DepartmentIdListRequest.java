package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: DepartmentIdListRequest
 *
 * @author: feiyang.duan
 * @date: 2022/9/7 11:25 AM
 * @description:
 */
@Data
public class DepartmentIdListRequest {
    private List<Long> deptIdList;
}
