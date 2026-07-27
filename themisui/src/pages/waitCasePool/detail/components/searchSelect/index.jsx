import { Form, Select, Spin } from 'antd';
import { useCallback, useState } from 'react';

import { HTTP_CODE } from '@/constant/httpCode';
import { constantCourt } from '@/services/waitCasePoolDetail';

const SearchSelect = (props) => {
  const { itemFormName } = props;

  const [foption, setFoption] = useState([]);
  const [fetching, setFetching] = useState(false);

  const handleSelectSearch = useCallback((value) => {
    searchFile(value);
  }, []);

  let timeout = null;

  const searchFile = useCallback(
    (value) => {
      if (timeout) {
        clearTimeout(timeout);
        timeout = null;
      }

      const fake = async () => {
        setFetching(true);
        setFoption([]);
        try {
          const res = await constantCourt({
            courtName: value,
            pageNum: 1,
            pageSize: 20,
          });
          if (res?.code === HTTP_CODE.SUCCESS) {
            setFetching(false);
            const options = res?.data?.list?.map((item) => {
              return {
                label: item,
                value: item,
              };
            });
            setFoption(options);
          }
        } catch (error) {
          setFetching(false);
        }
      };

      if (value) {
        timeout = setTimeout(fake, 300);
      } else {
        setFetching(false);
      }
    },
    [foption, timeout],
  );
  return (
    <Form.Item name={itemFormName} label="法院信息">
      <Select
        allowClear
        showSearch
        filterOption={false}
        placeholder="请选择"
        onSearch={handleSelectSearch}
        options={foption}
        notFoundContent={fetching ? <Spin size="small" /> : null}
      />
    </Form.Item>
  );
};
export default SearchSelect;
