package cn.fintecher.fplms.service.repository.jdbc;

import cn.fintecher.fplms.service.model.request.AllTagRequest;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Repository
public class CaseTagJdbcTemplate {
    private static final Logger LOGGER = LoggerFactory.getLogger(CaseTagJdbcTemplate.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Long> pageQuery(AllTagRequest request) {
        String MAIN_QUERY = "SELECT ci.id FROM plc_case_info ci " +
                "INNER JOIN plc_case_tag ct ON ci.id = ct.case_id " +
                "INNER JOIN plc_user_tag ut ON ut.id = ct.tag_id " +
                "WHERE 1=1 ";

        if (StringUtils.isNoneBlank(request.getCaseNumber())) {
            if (request.getCaseNumber().trim().contains(",") && !request.getCaseNumber().trim().startsWith(",")) {
                MAIN_QUERY += " AND ci.case_number IN ( " + request.getCaseNumber() + " ) ";
            } else {
                MAIN_QUERY += " AND ci.case_number = '" + request.getCaseNumber() + "'";
            }
        }
        if (StringUtils.isNoneBlank(request.getCustomerName())) {
            MAIN_QUERY += " AND ci.customer_name LIKE '" + request.getCustomerName() + "%'";
        }
        if (StringUtils.isNoneBlank(request.getTagName())) {
            MAIN_QUERY += " AND ut.description = '" + request.getTagName() + "'" + " or ut.code = '" + request.getTagName() + "'";
        }
        if (Objects.nonNull(request.getMinReviewerDate())) {
            MAIN_QUERY += " AND ut.reviewer_date >= '" + DateUtil.formatDateTime(request.getMinReviewerDate()) + "'";
        }
        if (Objects.nonNull(request.getMaxReviewerDate())) {
            MAIN_QUERY += " AND ut.reviewer_date <= '" + DateUtil.formatDateTime(request.getMaxReviewerDate()) + "'";
        }

        MAIN_QUERY += " GROUP BY ci.id ORDER BY ut.created_at DESC ";
//        MAIN_QUERY += " limit " + start + "," + size;
        LOGGER.info("plc_user_tag查询-:{}", MAIN_QUERY);

        List<Map<String, Object>> queryResultList = jdbcTemplate.queryForList(MAIN_QUERY);
        List<Long> resultList = new ArrayList<>();
        if (queryResultList.isEmpty()) {
            return resultList;
        }

        queryResultList.forEach(result -> resultList.add((Long) result.get("id")));
        return resultList;
    }

}
