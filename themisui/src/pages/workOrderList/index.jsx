/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-06-11 10:04:57
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-19 18:31:44
 * @FilePath: /themisui/src/pages/workOrderList/index.jsx
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */

import './index.less';

import { registerFilter, render as amisRender } from '@dataseed/amis';
import { useOutletContext } from 'umi';

import { useAuth } from '@/hooks';

import { crudJson } from './components/pageJson';

registerFilter('getUserTypeName', (userType, roleList) => {
  return (
    roleList.find((item) => item.paramCode === userType)?.paramName || userType
  );
});

const WorkOrderList = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  const [
    LOOK,
    REPLY_APPLY,
    WORK_ORDER_HANDLE,
    EYE,
    REASSIGN,
    UID_EDIT,
    DOWNLOAD_FILE,
  ] = checkAuth([893, 894, 895, 896, 1112, 1113, 1114]);

  registerFilter('creactTime', (value) => {
    const nowTimes = new Date(Date.now());
    const oldTimes = new Date(
      new Date(
        new Date().getFullYear(),
        new Date().getMonth() - 3,
        new Date().getDate(),
      ),
    );
    const getDate = (time, state) => {
      if (time) {
        const val = new Date(time);
        const Y = val.getFullYear();
        const M =
          val.getMonth() + 1 < 10
            ? `0${val.getMonth() + 1}`
            : val.getMonth() + 1;
        const D = val.getDate() < 10 ? `0${val.getDate()}` : val.getDate();
        return state === 'old' ? `${Y}-${M}-${D}` : `${Y}-${M}-${D}`;
      }
    };
    const oldDate = getDate(oldTimes, 'old');
    const nowDate = getDate(nowTimes, 'now');
    return [oldDate, nowDate];
  });

  registerFilter('handleAuth', (value) => {
    if (value.auth && value.handleOrder) {
      if (value.orderStatus === '1') {
        return true;
      }
      if (value.orderStatus === '2') {
        return true;
      }
    }
    return false;
  });

  registerFilter('handleAuth2', (value) => {
    if (value.auth && !value.handleOrder) {
      if (value.orderStatus === '1') {
        return true;
      }
      if (value.orderStatus === '2') {
        return true;
      }
    }
    return false;
  });

  // 0：展示 查看、转派
  // 1：展示 查看、转派、工单处理
  // 2：展示 查看、转派、工单处理
  // 3、4、5、6、7：展示 查看
  registerFilter('reassignShow', (value) => {
    if (value.auth) {
      if (value.orderStatus === '0') {
        return true;
      }
      if (value.orderStatus === '1') {
        return true;
      }
      if (value.orderStatus === '2') {
        return true;
      }
    }
    return false;
  });

  return (
    <div className="order-list-page">
      {amisRender(
        crudJson,
        {
          data: {
            LOOK,
            REPLY_APPLY,
            WORK_ORDER_HANDLE,
            EYE,
            REASSIGN,
            UID_EDIT,
            DOWNLOAD_FILE,
          },
          ignoreSchemaCheck: true,
        },
        env,
      )}
    </div>
  );
};

export default WorkOrderList;
