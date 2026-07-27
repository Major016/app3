import './index.less';

import { render as amisRender } from '@dataseed/amis';
import React, { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import { queryConstantConfig } from '@/service/rewardPunishmentService';
import { pageIndex } from './components/pageJson';

const TargetManage = () => {
  const { env } = useOutletContext();

  const [sceneOptions, setSceneOptions] = useState([]);

  /**
   * 导出轮询过程中，添加全局loading
   */
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    getSelectOptions();
  }, []);

  const getSelectOptions = async () => {
    const res = await queryConstantConfig({ paramCode: 'useScene' });
    setSceneOptions(handleOptions(res.data));
  };


  const handleOptions = (data) => {
    const list = data.map((item) => {
      return {
        label: item.paramName,
        value: item.paramCode,
      };
    });
    return list;
  };

  const updateLoading = (val, ...rest) => {
    setLoading(val);
  }

  return (
    <div className="performanceDetails">
      {amisRender(
        pageIndex(loading, updateLoading),
        {
          data: {sceneOptions},
        },
        env,
      )}
    </div>
  );
};

export default TargetManage;
