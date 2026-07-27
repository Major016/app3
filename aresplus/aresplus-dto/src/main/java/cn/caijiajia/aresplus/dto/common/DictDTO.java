package cn.caijiajia.aresplus.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 字典
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictDTO implements Serializable {
    private static final long serialVersionUID = -9063909643762727384L;
    @ApiModelProperty("Code")
    private String code;
    @ApiModelProperty("Name")
    private String name;
    @ApiModelProperty("是否隐藏：true 是，false 否")
    private Boolean isHidden;
    @ApiModelProperty("是否合并展示：true 是，false 否")
    private Boolean isMerge;
    @ApiModelProperty("是否是否默认选中：true 是，false 否")
    private Boolean isDefault;

    /**
     * 是否展示
     *
     * @return boolean true 是，false 否
     */
    public boolean needShow() {
        return null == this.isHidden || !this.isHidden;
    }

    /**
     * 是否合并展示
     *
     * @return boolean true 是，false 否
     */
    public boolean needMerge() {
        return null != isMerge && isMerge;
    }

    /**
     * 预先处理字典
     *
     * @param inputList dictDTOList
     * @return List<DictDTO>
     */
    public static List<DictDTO> preDealDict(List<DictDTO> inputList) {
        LinkedList<DictDTO> outputList = new LinkedList<>();
        StringBuilder mergeCodeSb = new StringBuilder();
        String mergeName = null;
        for (DictDTO dict : inputList) {
            if (dict.needShow()) {
                DictDTO dictDTO = new DictDTO();
                dictDTO.setCode(dict.getCode());
                dictDTO.setName(dict.getName());
                outputList.add(dictDTO);
            }
            if (dict.needMerge()) {
                mergeCodeSb.append(dict.getCode()).append(Constants.SEMICOLON_EN);
                // = last name
                mergeName = dict.getName();
            }
        }
        String mergeCode = mergeCodeSb.toString();
        if (StringUtils.isNotBlank(mergeCode) && StringUtils.isNotBlank(mergeName)) {
            DictDTO mergeDictDTO = new DictDTO();
            mergeDictDTO.setCode(mergeCode);
            mergeDictDTO.setName(mergeName);
            outputList.addFirst(mergeDictDTO);
        }
        return outputList;
    }

    /**
     * 转化为Map
     *
     * @param inputList inputList
     * @return Map<String, String>
     */
    public static Map<String, String> toMap(List<DictDTO> inputList) {
        return inputList.stream().collect(Collectors.toMap(DictDTO::getCode, DictDTO::getName, (key1, key2) -> key2));
    }

}