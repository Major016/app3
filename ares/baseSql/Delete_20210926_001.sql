
-- 2021/09/18 轩晨翔
-- 综合查询菜单和资源

DELETE FROM plc_role_resource WHERE role_id = '1' and reso_id = '12100';
DELETE FROM plc_role_resource WHERE role_id = '1' and reso_id = '12101';
DELETE FROM plc_role_resource WHERE role_id = '1' and reso_id = '12102';
DELETE FROM plc_role_resource WHERE role_id = '1' and reso_id = '12103';
DELETE FROM plc_role_resource WHERE role_id = '1' and reso_id = '12104';

DELETE FROM plc_resource WHERE id = '12100';
DELETE FROM plc_resource WHERE id = '12101';
DELETE FROM plc_resource WHERE id = '12102';
DELETE FROM plc_resource WHERE id = '12103';
DELETE FROM plc_resource WHERE id = '12104';

-- BZN 删除批量重置密码
DELETE FROM plc_role_resource where role_id=131;
