import { render as amisRender } from '@dataseed/amis';
import dayjs from 'dayjs';
import { useOutletContext, useSelector } from 'umi';

import { useAuth } from '@/hooks';

import pageJson from './components/pageJson';

/** 调解业务管理-调解案件池 */
const MediationCasePool = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  /** 拼接水印 */
  const { userInfo } = useSelector((s) => s.app);
  const watermarkName = userInfo.userName || 'Themis管理系统';
  const watermarkDate = dayjs().format('YYYYMMDD');
  const waterContent = `${watermarkName}-${watermarkDate}`;

  // 手工分案、结案权限、导出权限、立案通知书
  const [
    isPManualDivisionCaseBtn,
    isPCloseCaseBtn,
    isPExport,
    isPFileReview,
    isPCloseCaseDetailBtn,
    isKeepCaseBtn,
  ] = checkAuth([899, 900, 901, 902, 1038, 1155]);

  return (
    <div>
      {amisRender(
        pageJson(),
        {
          data: {
            isPManualDivisionCaseBtn,
            isPCloseCaseBtn,
            isPFileReview,
            isPExport,
            isPCloseCaseDetailBtn,
            isKeepCaseBtn,
            waterContent: ['仅供数禾业务使用，禁止外传！', waterContent],
          },
        },
        env,
      )}
    </div>
  );
};

export default MediationCasePool;
