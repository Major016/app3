package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DxAICallTaskParamResp
 *
 * @author liuxiang2640
 * @date 2024/09/24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DxAICallTaskParamResp {

    //授信时间
    private String clc_usr_adt_tim_rcn_lon;
    //初始授信额度
    private String clc_usr_adt_lmt_fst_all;
    //当前授信额度
    private String clc_usr_adt_lmt_lv0;
    //可用额度
    private String clc_usr_hvy_max_3_avl_lmt;
    //授信时间 用户最近一次登录时间
    private String clc_usr_lst_app_sta_tim;
    //用户最近一次发起时间
    private String clc_usr_lst_non_dcp_trs_tim;
    //用户当前授信利率(BT)
    private String clc_usr_new_adt_rat_btr;
    //授信时间
    private String clc_usr_new_adt_rat_csh;
    //用户当前授信利率(CASH)
    private String clc_usr_new_adt_rat_hgl;
    //最近一次贷中调额调升额度
    private String off_usr_last_adjlmt_add_lmt;
    //贷中交易流失户标签
    private String off_usr_lsh_out_day_flg;
    //最近一次调额时间（全部调额类型）
    private String off_usr_lst_adj_lmt_tim_micro_all;
    //用户最近一次动支时间
    private String off_usr_lst_ord_tim_all;
    //用户最近一次开始人脸识别时间
    private String clc_usr_iso_pho_tim;
    //用户最近一次开始身份验证时间
    private String clc_usr_iso_idt_tim;
    //用户最近一次开始银行卡绑定时间
    private String clc_usr_iso_crd_tim;
    //用户最近一次开始个人信息填写时间
    private String clc_usr_iso_inf_tim;
    //用户最近一次APP,H5,API,小程序渠道申完时间
    private String clc_usr_iso_ato_tim;
    //最近一次授信时间（所有重资产（去除急现贷，c2））
    private String clc_usr_grp_zjy_csx_sjs_yzz_cqc_jxd_c2;
    //最近一次小程序活跃时间
    private String clc_usr_latest_login_time_mp;
    //促申完睡眠户授信模型分
    private String off_usr_promote_apply_finish_sleep_audit_model_score_dp;
    //用户进件姓式
    private String local_apply_user_last_name;
    //性别（还呗app进件表）
    private String syn_usr_apl_idt_gen;


    private String is_turn;
    private String is_black;
    private String clc_usr_max_dx_rrt_end;
    private String usr_forbid_call_end_tim;
    private String clc_usr_fst_log_tim_all;
    private String clc_usr_lst_adt_apy_tim_hvy;
    private String clc_usr_lst_reaudit_apply_time;
    private String clc_usr_adt_lmt_itr;
    private String clc_usr_frt_fq_ord_tim;
    private String clc_usr_fst_lnd_tim_csh_bt_hl;
    private String clc_usr_avl_lmt_lv0;
    private String clc_usr_adt_tim_rcn_lon_wo_asset_label;
    private String system_atom_dsp_idcard_complete_gender;
    private String system_atom_dsp_idcard_complete_name;

}
