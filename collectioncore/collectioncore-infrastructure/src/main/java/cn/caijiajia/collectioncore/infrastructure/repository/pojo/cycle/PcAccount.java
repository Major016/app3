package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "t_pc_account")
public class PcAccount {

    private String accountId;

    private String tenantId;

    private int accountType;

    private int status;

    private String userName;

    private String password;

    private String salt;

    private String realName;

    private String nickName;

    private String avatar;

    private String phone;

    private String memo;

    private String departmentId;

    private String departmentIds;

    private String secret;

    private String roleIdList;
}
