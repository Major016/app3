package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcInnerssoUser;
import org.apache.ibatis.annotations.Param;

/**
 * PlcInnerssoUserExtMapper
 *
 * @author shijianpeng
 */
public interface PlcInnerssoUserExtMapper extends PlcInnerssoUserMapper {

    /**
     * selectByUserUidAndIsDeleted
     *
     * @param userUid   用户Uid
     * @param isDeleted 是否删除
     * @return PlcInnerssoUser
     */
    PlcInnerssoUser selectByUserUidAndIsDeleted(@Param("userUid") String userUid, @Param("isDeleted") Integer isDeleted);

}
