package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcInnerssoUser;
import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.feign.idaas.vo.StaffInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * InnerssoUserConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InnerssoUserConverter {

    /**
     * toPlcInnerssoUser
     *
     * @param staffInfo staffInfo
     * @return PlcInnerssoUser
     */
    @Mapping(target = "userName", source = "username")
    @Mapping(target = "sex", source = "gender", defaultValue = "2")
    @Mapping(target = "secondEntry", source = "isEnterSecondTime")
    @Mapping(target = "resignationTime", source = "lastWorkDate")
    @Mapping(target = "entryTime", source = "entryDate")
    @Mapping(target = "dept", source = "deptName")
    @Mapping(target = "deptId", source = "orgId")
    @Mapping(target = "empNo", source = "employeeNo")
    @Mapping(target = "city", source = "place")
    @Mapping(target = "fullName", source = "commonName")
    @Mapping(target = "userUid", source = "userId")
    PlcInnerssoUser toPlcInnerssoUser(StaffInfo staffInfo);

    /**
     * toPlcUser
     *
     * @param staffInfo staffInfo
     * @return PlcUser
     */
    @Mapping(target = "userUid", source = "userId")
    @Mapping(target = "entryTime", source = "entryDate")
    @Mapping(target = "jobMarket", source = "place")
    @Mapping(target = "userEmail", source = "email")
    @Mapping(target = "employeeNumber", source = "employeeNo")
    @Mapping(target = "realName", source = "commonName")
    @Mapping(target = "userName", source = "username")
    PlcUser toPlcUser(StaffInfo staffInfo);

}
