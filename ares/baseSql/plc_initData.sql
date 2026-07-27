-- 初始化数据语句，系统运行依赖的一些初始化数据

-- 清理初始化数据涉及的表 czp 2021-07-08
delete from plc_role_resource;
delete from plc_user_role;
delete from plc_resource;
delete from plc_role;
delete from plc_user;
delete from plc_department;
delete from plc_system_param;

-- ----------------------------
-- Records of plc_resource 菜单表
-- ----------------------------
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (10, '2020-12-29 16:42:58', 1, '超级管理员', 'xitongshezhi', '系统设置', NULL, NULL, 10009, 'DIRECTORY', '/system-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (12, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '角色管理', 10, NULL, 1002, 'MENU', '/system-manage/role-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (13, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '机构与用户', 10, NULL, 1001, 'MENU', '/system-manage/user-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (14, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '系统参数设置', 10, NULL, 1003, 'MENU', '/system-manage/system-parameter-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (15, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '电话码管理', 10, NULL, 1004, 'MENU', '/system-manage/tel-code-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (16, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '红警名单管理', 10, NULL, 1005, 'MENU', '/system-manage/blacklist-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (17, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '坐席号管理', 10, NULL, 1006, 'MENU', '/system-manage/agent-number-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (18, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '常量配置管理', 10, NULL, 1007, 'MENU', '/system-manage/constant-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (200, '2020-12-29 16:42:58', 1, '超级管理员', 'tel', '电催管理', NULL, NULL, 10003, 'DIRECTORY', '/telephone-collection-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (202, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '个人案件池', 200, NULL, 20200, 'MENU', '/telephone-collection-manage/tel-person-case-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (203, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '团队案件池', 200, NULL, 20300, 'MENU', '/telephone-collection-manage/tel-team-case-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (205, '2020-12-29 16:42:58', 1, '超级管理员', NULL, '出催案件池', 200, NULL, 20500, 'MENU', '/telephone-collection-manage/tel-settle-case-manage', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (206, '2020-12-29 16:42:58', 1, '超级管理员', '', '全部案件池', 200, '', 20600, 'MENU', '/telephone-collection-manage/tel-all-case-manage', 'zd', '2020-12-29 16:42:10', '2021-6-23 20:15:49', '2021-6-23 20:15:55', '2021-6-23 20:15:52');
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (2510, '2021-6-17 17:01:39', 1, '超级管理员', 'guizema', '分案管理', NULL, NULL, 15006, 'DIRECTORY', '/division-manage', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (2508, '2021-6-17 16:42:58', 1, '超级管理员', '', '规则码配置', 2510, NULL, 1, 'MENU', '/division-manage/rules-code-config', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (2509, '2021-6-17 16:59:35', 1, '超级管理员', NULL, '分配结果列表', 2510, NULL, 2, 'MENU', '/division-manage/allocation-result', 'zd', '2021-6-17 16:59:23', NULL, NULL, NULL);


-- ----------------------------
-- Records of plc_role   角色表
-- ----------------------------
INSERT INTO `plc_role` VALUES ('1', '2020-12-29 16:53:49', '1', '超级管理员', '管理员', '2021-01-29 15:35:59', '6', '', '超级管理员', '超级管理员', 'ENABLED', 'zd', '2020-12-29 16:53:49', null, null, null);


-- ----------------------------
-- Records of plc_role_resource  角色权限表
-- ----------------------------
INSERT INTO `plc_role_resource` VALUES ('1', '10');
INSERT INTO `plc_role_resource` VALUES ('1', '12');
INSERT INTO `plc_role_resource` VALUES ('1', '13');
INSERT INTO `plc_role_resource` VALUES ('1', '14');
INSERT INTO `plc_role_resource` VALUES ('1', '15');
INSERT INTO `plc_role_resource` VALUES ('1', '16');
INSERT INTO `plc_role_resource` VALUES ('1', '17');
INSERT INTO `plc_role_resource` VALUES ('1', '18');
INSERT INTO `plc_role_resource` VALUES ('1', '200');
INSERT INTO `plc_role_resource` VALUES ('1', '202');
INSERT INTO `plc_role_resource` VALUES ('1', '203');
INSERT INTO `plc_role_resource` VALUES ('1', '205');
INSERT INTO `plc_role_resource` VALUES ('1', '206');
INSERT INTO `plc_role_resource` VALUES ('1', '2510');
INSERT INTO `plc_role_resource` VALUES ('1', '2508');
INSERT INTO `plc_role_resource` VALUES ('1', '2509');

-- ----------------------------
-- Records of plc_user   用户表
-- ----------------------------
INSERT INTO `plc_user` VALUES ('1', '超级管理员', 'superadmin', '111', 'OPEN', '1.00', '21218cca77804d2ba1922c33e0151105', null, null, 'ONTHEJOB', '1', '1', '2021-06-21 10:29:19', null, '1', '超级管理员', null, null, null);


-- ----------------------------
-- Records of plc_user_role  用户角色表
-- ----------------------------
INSERT INTO `plc_user_role` VALUES ('1', '1');