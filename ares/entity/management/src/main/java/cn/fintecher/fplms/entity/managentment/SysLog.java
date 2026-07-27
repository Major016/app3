package cn.fintecher.fplms.entity.managentment;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "plc_sys_log")
public class SysLog implements Serializable {
    private static final long serialVersionUID = -1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String userName;

    private String realName;

    private String url;

    private String time;

    private String method;

    private String params;

    private String ip;


}
