

INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`,`operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (603, NULL, '排班管理','/system-manage/workforce-manage', 10, 1, 'MENU', NULL, 1, 'zd', '超级管理员', NOW(), NOW(),NULL, NOW(), NULL);

INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`,`operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (604, NULL, '稽核查询','/system-manage/audit-search', 10, 1, 'MENU', NULL, 1, 'zd', '超级管理员', NOW(), NOW(), NULL, NOW(), NULL);

INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 603);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 604);


-- 委外相关的菜单和权限
INSERT INTO `plc_resource`(id,icon,name,url,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25149, 'outsource','委外管理', '/outsource-manage','DIRECTORY', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,name,url,parent,reso_sort,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25150, '外包公司管理', '/outsource-manage/company-manage', 25149, 1, 'MENU', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,name,url,parent,reso_sort,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25151, '委外待分配池', '/outsource-manage/allot-pool', 25149, 2, 'MENU', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,name,url,parent,reso_sort,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25152, '委外批次列表', '/outsource-manage/batch-list', 25149, 3, 'MENU', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,name,url,parent,reso_sort,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25153, '委外客户列表', '/outsource-manage/client-list', 25149, 4, 'MENU', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,icon,name,url,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25154, 'out-collection','委外催收', '/outsource-collection-manage','DIRECTORY', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,name,url,parent,reso_sort,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25155, '团队案件池', '/outsource-collection-manage/out-team-case-manage', 25154, 1, 'MENU', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT INTO `plc_resource`(id,name,url,parent,reso_sort,type,operator_id,operator_code,operator_real_name,create_time,time_created,created_at,updated_at)
VALUES (25156, '个人案件池', '/outsource-collection-manage/out-person-case-manage', 25154, 1, 'MENU', 1, 'superadmin', '超级管理员', now(),now(), now(),now());

INSERT plc_role_resource(role_id,reso_id) VALUES(1,25149);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25150);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25151);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25152);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25153);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25154);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25155);
INSERT plc_role_resource(role_id,reso_id) VALUES(1,25156);


-- 审批管理 菜单-----2021/8/30
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (400, 'shenpi', '审批管理', '/approval-manage', NULL, NULL, 'DIRECTORY', NULL, 1, 'superadmin', '超级管理员', '2021-08-10 10:20:48', '2021-08-10 10:20:52', NULL, '2021-08-10 10:20:54', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (401, '', '审批查询', '/approval-manage/approval-search', 400, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-10 10:21:09', '2021-08-10 10:21:07', NULL, '2021-08-10 10:21:04', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (402, NULL, '我的审批申请', '/approval-manage/approval-apply', 400, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-10 10:21:09', '2021-08-10 10:21:07', NULL, '2021-08-10 10:21:04', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (403, NULL, '我的审批', '/approval-manage/own-approval', 400, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-10 10:21:09', '2021-08-10 10:21:07', NULL, '2021-08-10 10:21:04', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (404, NULL, '审批流程设置', '/approval-manage/approval-task', 400, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-10 10:21:09', '2021-08-10 10:21:07', NULL, '2021-08-10 10:21:04', NULL);

INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 400);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 401);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 402);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 403);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 404);


-- 停催管理 菜单-----2021/8/30
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES ('300', 'stop-manage', '停催管理', '/stop-collection-manage', NULL, NULL, 'DIRECTORY', NULL, '1', 'superadmin', '超级管理员', '2021-08-06 16:42:29', '2021-08-06 16:42:36', NULL, '2021-08-06 16:42:42', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES ('301', NULL, '客户停催管理', '/stop-collection-manage/customer-stop-manage', '300', NULL, 'MENU', NULL, '1', 'superadmin', '超级管理员', '2021-08-06 16:43:49', '2021-08-06 16:43:54', NULL, '2021-08-06 16:43:58', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES ('302', NULL, '电话停催管理', '/stop-collection-manage/phone-stop-manage', '300', NULL, 'MENU', NULL, '1', 'superadmin', '超级管理员', '2021-08-06 16:45:14', '2021-08-06 16:45:22', NULL, '2021-08-06 16:45:27', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES ('303', NULL, '短信停催管理', '/stop-collection-manage/sms-stop-manage', '300', NULL, 'MENU', NULL, '1', 'superadmin', '超级管理员', '2021-08-06 16:45:18', '2021-08-06 16:45:24', NULL, '2021-08-06 16:45:29', NULL);

INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES ('1', '300');
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES ('1', '301');
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES ('1', '302');
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES ('1', '303');

INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES
(12100, '2020-12-29 16:42:58', 1, '超级管理员', 'tel', '综合管理', NULL, NULL, 10003, 'DIRECTORY', '/integrated-management', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES
(12101, '2020-12-29 16:42:58', 1, '超级管理员', 'anjianchazhao', '综合查询', NULL, NULL, 2100, 'MENU', '/integrated-management/integrated-query', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES
(12102, '2020-12-29 16:42:58', 1, '超级管理员', '', '案件流水查询', NULL, NULL, 2100, 'MENU', '/integrated-management/case-flow-inquiry', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES
(12103, '2020-12-29 16:42:58', 1, '超级管理员', '', '短信流水查询', NULL, NULL, 2100, 'MENU', '/integrated-management/sms-flow-inquiry', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_resource` (`id`, `create_time`, `operator_id`, `operator_real_name`, `icon`, `name`, `parent`, `remark`, `reso_sort`, `type`, `url`, `operator_code`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES
(12104, '2020-12-29 16:42:58', 1, '超级管理员', '', 'Inbound查询', NULL, NULL, 2100, 'MENU', '/integrated-management/inbound-query', 'zd', '2020-12-29 16:42:10', NULL, NULL, NULL);



INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (500, 'kequnguanli', '客群管理', '/customer-group-management', NULL, NULL, 'DIRECTORY', NULL, 1, 'superadmin', '超级管理员', '2021-08-11 14:00:44', '2021-08-11 14:04:44', NULL, '2021-08-11 14:04:48', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (501, NULL, '标签管理', '/customer-group-management/label-creation', 500, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-11 14:00:44', '2021-08-11 14:04:44', NULL, '2021-08-11 14:04:48', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (502, NULL, '案件调整管理', '/customer-group-management/case-adjustment-type-setting', 500, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-11 14:00:44', '2021-08-11 14:04:44', NULL, '2021-08-11 14:04:48', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (503, NULL, '案件调整', '/customer-group-management/case-type-adjustment', 500, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-11 14:00:44', '2021-08-11 14:04:44', NULL, '2021-08-11 14:04:48', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (504, NULL, '客户标签调整', '/customer-group-management/customer-label-adjustment', 500, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-11 14:00:44', '2021-08-11 14:04:44', NULL, '2021-08-11 14:04:48', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (505, NULL, '客户标签查询', '/customer-group-management/customer-tag-query', 500, NULL, 'MENU', NULL, 1, 'superadmin', '超级管理员', '2021-08-11 14:00:44', '2021-08-11 14:04:44', NULL, '2021-08-11 14:04:48', NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (12105, 'tel', '客户标签轨迹查询', '/integrated-management/customer-label-track-query', 12100, 5, 'MENU', NULL, 1, 'zd', '超级管理员', '2020-12-29 16:42:58', '2020-12-29 16:42:10', NULL, NULL, NULL);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 500);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 501);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 502);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 503);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 504);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 505);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 12105);

INSERT INTO `plc_system_param` (`create_time`, `created_at`, `operator_code`, `operator_id`, `operator_real_name`, `time_created`,                                `time_modified`, `updated_at`, `update_real_name`, `update_time`, `update_user_id`, `company_code`, `description`, `param_code`, `param_name`,                                `param_sign`, `param_status`, `param_value`) VALUES ( NOW(),  NOW(), 'superadmin', 1, '超级管理员',  NOW(), NULL, NULL,                                                                                      '超级管理员',  NOW(), 1, NULL, '默认密码', 'sysParam.defaultOverdueMonth', '默认密码过期时间单位:（月）', 'ENABLED', 'ENABLED', '3');


INSERT INTO `ares`.`plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (600, 'xitongjiankong', '系统监控', '/system-monitoring', NULL, 1, 'DIRECTORY', NULL, 1, 'zd', '超级管理员', '2021-08-14 15:20:05', '2021-08-14 15:20:07', NULL, '2021-08-14 15:20:10', NULL);
INSERT INTO `ares`.`plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (601, NULL, '日批监控', '/system-monitoring/day-of-monitoring', 600, 1, 'MENU', NULL, 1, 'zd', '超级管理员', '2021-08-14 15:20:05', '2021-08-14 15:20:07', NULL, '2021-08-14 15:20:10', NULL);
INSERT INTO `ares`.`plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (602, NULL, '日批手动处理', '/system-monitoring/daily-batch-manual-processing', 600, 1, 'MENU', NULL, 1, 'zd', '超级管理员', '2021-08-14 15:20:05', '2021-08-14 15:20:07', NULL, '2021-08-14 15:20:10', NULL);

INSERT INTO `ares`.`plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 600);
INSERT INTO `ares`.`plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 601);
INSERT INTO `ares`.`plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 602);


INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (700, 'msgNotice', '消息通知', '/message-notice', NULL, 1, 'DIRECTORY', NULL, 1, 'zd', '超级管理员', '2021-08-14 15:20:05', '2021-08-14 15:20:07', NULL, '2021-08-14 15:20:10', NULL);

INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES (701, NULL, '系统广播', '/message-notice/system-broadcast', 700, 1, 'MENU', NULL, 1, 'zd', '超级管理员', '2021-08-14 15:20:05', '2021-08-14 15:20:07', NULL, '2021-08-14 15:20:10', NULL);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 700);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 701);


-- 2021/09/18 轩晨翔
-- 综合查询菜单和资源

DELETE FROM plc_resource WHERE id = '12100';
DELETE FROM plc_resource WHERE id = '12101';
DELETE FROM plc_resource WHERE id = '12102';
DELETE FROM plc_resource WHERE id = '12103';
DELETE FROM plc_resource WHERE id = '12104';

INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES('12100','tel','综合管理','/integrated-management',NULL,'10003','DIRECTORY',NULL,'1','zd','超级管理员','2020-12-29 16:42:58','2020-12-29 16:42:10',NULL,NULL,NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES('12101','anjianchazhao','综合查询','/integrated-management/integrated-query','12100','1','MENU',NULL,'1','zd','超级管理员','2020-12-29 16:42:58','2020-12-29 16:42:10',NULL,NULL,NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES('12102','','案件流水查询','/integrated-management/case-flow-inquiry','12100','2','MENU',NULL,'1','zd','超级管理员','2020-12-29 16:42:58','2020-12-29 16:42:10',NULL,NULL,NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES('12103','','短信流水查询','/integrated-management/sms-flow-inquiry','12100','3','MENU',NULL,'1','zd','超级管理员','2020-12-29 16:42:58','2020-12-29 16:42:10',NULL,NULL,NULL);
INSERT INTO `plc_resource` (`id`, `icon`, `name`, `url`, `parent`, `reso_sort`, `type`, `remark`, `operator_id`, `operator_code`, `operator_real_name`, `create_time`, `time_created`, `time_modified`, `created_at`, `updated_at`) VALUES('12104','','Inbound查询','/integrated-management/inbound-query','12100','4','MENU',NULL,'1','zd','超级管理员','2020-12-29 16:42:58','2020-12-29 16:42:10',NULL,NULL,NULL);

INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 12100);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 12101);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 12102);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 12103);
INSERT INTO `plc_role_resource` (`role_id`, `reso_id`) VALUES (1, 12104);


-- 2021-09-26 陈玉虎 客群菜单页面名称调整
UPDATE plc_resource set name ='客户标签管理' where name ='标签管理';
UPDATE plc_resource set name ='客户标签组管理' where name ='案件调整管理';
UPDATE plc_resource set name ='客户标签组调整' where name ='案件调整';

-- 2021-09-26 陈玉虎 系统目录排序调整
UPDATE plc_resource set reso_sort = 1 where name ='分案管理';
UPDATE plc_resource set reso_sort = 2 where name ='电催管理';
UPDATE plc_resource set reso_sort = 3 where name ='停催管理';
UPDATE plc_resource set reso_sort = 4 where name ='委外管理';
UPDATE plc_resource set reso_sort = 5 where name ='委外催收';
UPDATE plc_resource set reso_sort = 6 where name ='审批管理';
UPDATE plc_resource set reso_sort = 7 where name ='客群管理';
UPDATE plc_resource set reso_sort = 8 where name ='综合管理';
UPDATE plc_resource set reso_sort = 9 where name ='模板管理';
UPDATE plc_resource set reso_sort = 10 where name ='消息通知';
UPDATE plc_resource set reso_sort = 11 where name ='系统监控';
UPDATE plc_resource set reso_sort = 12 where name ='系统设置';

-- 2021-09-26 陈玉虎
-- 电催管理菜单排序
UPDATE plc_resource set reso_sort = 1 where name ='全部案件池';
UPDATE plc_resource set reso_sort = 2 where name ='个人案件池';
UPDATE plc_resource set reso_sort = 3 where name ='团队案件池';
UPDATE plc_resource set reso_sort = 4 where name ='出催案件池';
-- 停催管理菜单排序
UPDATE plc_resource set reso_sort = 1 where name ='客户停催管理';
UPDATE plc_resource set reso_sort = 2 where name ='电话停催管理';
UPDATE plc_resource set reso_sort = 3 where name ='短信停催管理';
-- 委外催收菜单排序
UPDATE plc_resource set reso_sort = 2 where name ='短信停催管理';
-- 综合管理菜单排序
UPDATE plc_resource set reso_sort = 4 where name ='客户标签轨迹查询';
UPDATE plc_resource set reso_sort = 5 where name ='Inbound查询';
