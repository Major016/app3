package cn.caijiajia.collection.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Table;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "cust_prop_check_log")
public class CustPropCheckLog {

    private Long id;

    private String username;

    private String clientip;

    private String keys;

    private String uid;

    private String status;

    private String resCon;

    private Date createdAt;

    private Date updatedAt;

}