import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { Authorized } from '@dataseed/pro-components';
import { useOutletContext } from 'umi';

import PageJson from './components/pageJson';

const BadgeRecordPage = (props) => {
  const { env } = useOutletContext();
  const { checkAuthority } = props;

  const REVIEW = checkAuthority('distribution-review'); // 发放审核
  const RECYCLE = checkAuthority('distribution-recycle'); // 回收
  const MANUAL_DISTRIBUTION = checkAuthority('manual-distribution'); // 手工发放

  return (
    <div className="badgeRecord">
      {amisRender(
        PageJson,
        {
          data: {
            REVIEW,
            RECYCLE,
            MANUAL_DISTRIBUTION,
          },
          standardMode: true,
        },
        env,
      )}
    </div>
  );
};

export default Authorized.useAuthority('/collectionui/#/badgeRecord')(
  BadgeRecordPage,
);
