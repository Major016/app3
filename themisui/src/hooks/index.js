import { useSelector } from 'umi';

/**
 * 权限hook
 * 用法：
 * const checkAuth = useAuth();
 * const [add, delete] = checkAuth(['200', '201']);
 *
 */
export const useAuth = () => {
  // 获取资源码集合
  const { controlResource = [] } = useSelector((s) => s.app);

  function checkAuth(auths) {
    if (auths === null || auths === undefined) {
      console.error('未传入权限');
      return [];
    }

    const _auths = Array.isArray(auths) ? auths : [auths];
    return _auths.map((auth) =>
      controlResource.some((item) => item.id === auth),
    );
  }
  return checkAuth;
};
