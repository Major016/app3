import $http from '@lattebank/webadmin-http';
import { useRequest } from 'ahooks';
import { useLocation } from 'umi';

const apiAuthppComponents = (pathName) =>
  $http.get(
    `/infraopr/authpp-components?pathname=${encodeURIComponent(
      `/collectionui/#${pathName}`,
    )}`,
  );

export const useCheckAuthority = (path) => {
  const { pathname } = useLocation();
  // eslint-disable-next-line no-param-reassign
  path = path || pathname;
  const { data } = useRequest(apiAuthppComponents, { defaultParams: [path] });
  const list = data?.data || [];

  function checkAuthority(names) {
    if (Array.isArray(names))
      return names.map((name) => list.some((item) => item === name));
    return list.some((item) => item === names);
  }
  return checkAuthority;
};
