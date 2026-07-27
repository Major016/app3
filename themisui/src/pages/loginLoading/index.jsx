/* eslint-disable */
import './index.less';

//  人脸登录loading页
import { message, Spin, Tabs } from 'antd';
import { useEffect, useState } from 'react';
import { history, useDispatch, useLocation } from 'umi';

import { useLoginReq } from '@/services/login';
// import { codeGenerate, useLoginReq,faceRecognizeCheck,faceRecognizeAgreement,faceRecognizeUrl } from '@/services/login';

const { TabPane } = Tabs;
const CODE_ERR = 17000006;

const LoginLoadingPage = () => {
  const dispatch = useDispatch();
  const loginReq = useLoginReq({ onSuccess, onError });
  const [codeErr, setCodeErr] = useState(undefined);
  const [spinning, setSpinning] = useState(true);
  const loc = useLocation();

  function onSuccess(data) {
    localStorage.setItem('x-themis-token', data.token);
    localStorage.setItem('x-themis-id', data.userId);
    setSpinning(false);
    history.push('/welcome');
  }

  async function onError(err) {
    message.error(err.message || '登录失败');
    setSpinning(false);
    setTimeout(() => {
      history.push('/login');
    }, 1000);
  }

  useEffect(() => {
    const queryParams = new URLSearchParams(loc?.search);
    const params = {
      loginWay: 'FACE',
      faceLogin: {
        orderNo: queryParams.get('orderNo') || '',
        code: queryParams.get('code') || '',
        newSign: queryParams.get('newSign') || '',
        h5faceId: queryParams.get('h5faceId') || '',
      },
      userName: queryParams.get('userName') || '',
    };
    loginReq.run(params);
  }, []);

  return (
    <section className="login-loading-page fullScreen">
      <div className="spin-container">
        <Spin spinning={spinning} size="large" />
      </div>
    </section>
  );
};

export default LoginLoadingPage;
