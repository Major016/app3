package cn.fintecher.fplms.entity.managentment;


import lombok.Data;

import javax.persistence.*;

@Data
@Entity
@Table(name = "plc_company_department")
@org.hibernate.annotations.Table(appliesTo = "plc_company_department",comment = "委外公司-组织机构关联表")
public class CompanyDepartment {

    private static final long serialVersionUID = -1L;

    @Id // 添加一个空的id标识，因为jpa在映射实体是需要一个id，这个必须

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id", nullable = false, columnDefinition = "bigint(20) comment '委外公司id'", unique = false)
    private Long companyId;


    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dept_id", nullable = false, columnDefinition = "bigint(20) comment '组织机构id'", unique = false)
    private Long deptId;





}
