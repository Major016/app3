package cn.fintecher.fplms.service.repository.jdbc;

import cn.fintecher.fplms.entity.domain.OutAllotResultCountDO;
import groovy.util.logging.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: OutAllotResultExtRepository
 *
 * @author: feiyang.duan
 * @date: 2022/9/28 10:46 AM
 * @description:
 */
@Repository
@Slf4j
public class OutAllotResultExtRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<OutAllotResultCountDO> queryCountByBatchAndStatus(String batchNo, String status) {
        String sql = "SELECT rule_code,count(id) as `count` FROM `plc_out_allot_result` " +
                " WHERE batch_no=? AND `distribute_status`=?  GROUP BY rule_code;";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(OutAllotResultCountDO.class), batchNo, status);
    }
}
