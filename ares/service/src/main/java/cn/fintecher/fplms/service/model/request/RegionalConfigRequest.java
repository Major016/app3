package cn.fintecher.fplms.service.model.request;


import lombok.Data;

import java.util.Date;

@Data
public class RegionalConfigRequest  {

    /**
     * id
     */
    private  long  id;
    /**
     * 大区名称
     */
    private String areaName;
    /**
     * 大区编码
     */
    private String areaCode;
    /**
     * 选择的城市cccc
     */
    private String cityName;
    /**
     * 选择的城市
     */
    private String  updateName;

    /**
     * 修改时间
     */
    private Date updateTime;

}
