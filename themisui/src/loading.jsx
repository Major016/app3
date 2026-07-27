import { Spin } from 'antd';

const Loading = () => (
  <div
    style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      alignContent: 'center',
      height: '100%',
    }}
  >
    <Spin size="large" />
  </div>
);

export default Loading;
