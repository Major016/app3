/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2023-12-22 15:07:49
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-08-13 18:08:43
 * @FilePath: /themisui/src/pages/myApplication/index.jsx
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import './index.less';

import { render as amisRender } from '@dataseed/amis';
import { useEffect, useState } from 'react';
import { useOutletContext } from 'umi';

import { useAuth } from '@/hooks';

import pageJson from './components/pageJson';

const MyApplication = () => {
  const { env } = useOutletContext();
  const checkAuth = useAuth();

  const [LOOK] = checkAuth([873]);

  const [previewModalVisiable, setPreviewModalVisiable] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const handleClickModalClose = () => {
    setPreviewModalVisiable(false);
  };

  useEffect(() => {
    if (previewModalVisiable) {
      document.oncontextmenu = () => {
        return false;
      };
    } else {
      document.oncontextmenu = () => {
        return true;
      };
    }
  }, [previewModalVisiable]);

  return (
    <div className="myApplication">
      {amisRender(
        pageJson({
          previewUrl,
          previewModalVisiable,
          setPreviewUrl,
          setPreviewModalVisiable,
          handleClickModalClose,
        }),
        {
          data: {
            LOOK,
          },
        },
        env,
      )}
    </div>
  );
};

export default MyApplication;
