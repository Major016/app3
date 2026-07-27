import { useAuth } from '@/hooks';

/**
 * Auth 组件，接收权限码
 */
const Auth = ({ children, auth }) => {
  const checkAuth = useAuth();
  const [hasAuth] = checkAuth(auth);

  return hasAuth ? children : null;
};

Auth.displayName = 'Auth';

Auth.useAuth = useAuth;

export default Auth;
