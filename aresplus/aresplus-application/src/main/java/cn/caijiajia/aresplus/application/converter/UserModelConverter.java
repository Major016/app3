package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.dto.enums.CallAssistType;
import cn.caijiajia.aresplus.dto.enums.CommonState;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.collectionbase.model.CallAssistInfo;
import org.mapstruct.*;

import java.util.Objects;

/**
 * UserModelConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserModelConverter {

    /**
     * toUserModel
     * @param old UserModel
     * @return UserModel
     */
    @Mapping(target = "callAssistInfo", ignore = true)
    @Mapping(target = "userStatus", ignore = true)
    @Mapping(target = "callAssistType", ignore = true)
    UserModel toUserModel(BaseUserModel old);

    /**
     * toCallAssistInfo
     * @param old old
     * @return CallAssistInfo
     */
    cn.caijiajia.aresplus.domain.vo.CallAssistInfo toCallAssistInfo(CallAssistInfo old);

    /**
     * toUserModelAfter
     * @param old old
     * @param newUserModel newUserModel
     */
    @AfterMapping
    default void toUserModelAfter(BaseUserModel old, @MappingTarget UserModel newUserModel) {
        //转换枚举值
        newUserModel.setUserStatus(INameConvertEnumUtils.convertToEnum(CommonState.class, String.valueOf(old.getUserStatus())));
        newUserModel.setCallAssistType(INameConvertEnumUtils.convertToEnum(CallAssistType.class, String.valueOf(old.getCallAssistType())));
        // 处理callAssistInfo
        if (Objects.nonNull(old.getCallAssistInfo())) {
            newUserModel.setCallAssistInfo(toCallAssistInfo(old.getCallAssistInfo()));
        }
    }
}
