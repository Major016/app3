/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-04-22 11:40:01
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-14 15:49:15
 * @FilePath: /themisui/src/components/Menus/util.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import {
  AuditOutlined,
  ContainerOutlined,
  ExceptionOutlined,
  FileSearchOutlined,
  FileSyncOutlined,
  FileTextOutlined,
  HomeOutlined,
} from '@ant-design/icons';

const menuIconMap = {
  assetCaseManage: <FileTextOutlined />,
  workOrderManage: <ContainerOutlined />,
  reportManage: <HomeOutlined />,
  caseManage: <AuditOutlined />,
  synthesisManage: <ExceptionOutlined />,
  approvalManage: <FileSearchOutlined />,
  mediationBusinessManage: <FileSyncOutlined />,
};

export const getMenuIcon = (icon) => {
  return menuIconMap[icon];
};
