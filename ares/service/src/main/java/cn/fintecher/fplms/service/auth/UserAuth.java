package cn.fintecher.fplms.service.auth;

import lombok.Data;

import java.util.Set;

/**
 * The type User auth.
 */
@Data
public class UserAuth {

    // 综合查询权限
    private boolean synthesizeQuery = false;

    // Inbound查询权限
    private boolean inBoundQuery = false;

    // 电催团队案件池
    private boolean telTeamQuery = false;

    // 电催全部案件池
    private boolean telAllQuery = false;

    // 电催全部案件池
    private boolean telPersonQuery = false;

    // 委外团队案件池
    private boolean outTeamQuery = false;

    private boolean outPersonQuery = false;

    // 调解个人案件池
    private boolean medPersonQuery = false;

    // 调解团队案件池
    private boolean medTeamQuery = false;

    // 调解全部案件池
    private boolean medAllQuery = false;


    private Set<Long> resourceIdSet;
}
