import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { authApi, configureApiAuth } from '../services/api';
import { AuthContext, ROLES } from './authContextStore';

const SESSION_HINT_KEY = 'codejudge_has_session';

function hasSessionHint() {
  try {
    return window.localStorage.getItem(SESSION_HINT_KEY) === '1';
  } catch {
    return false;
  }
}

function setSessionHint(active) {
  try {
    if (active) {
      window.localStorage.setItem(SESSION_HINT_KEY, '1');
    } else {
      window.localStorage.removeItem(SESSION_HINT_KEY);
    }
  } catch {
    // Ignore storage failures
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [accessToken, setAccessToken] = useState(null);
  const accessTokenRef = useRef(null);
  const [loading, setLoading] = useState(() => hasSessionHint());

  const clearSession = useCallback(() => {
    accessTokenRef.current = null;
    setSessionHint(false);
    setUser(null);
    setAccessToken(null);
  }, []);

  const applySession = useCallback((authResponse) => {
    accessTokenRef.current = authResponse.accessToken;
    setSessionHint(true);
    setAccessToken(authResponse.accessToken);
    setUser(authResponse.user);
    return authResponse;
  }, []);

  const refreshSession = useCallback(async () => {
    const data = await authApi.refresh();
    return applySession(data);
  }, [applySession]);

  useEffect(() => {
    configureApiAuth({
      getAccessToken: () => accessTokenRef.current,
      onRefreshToken: async () => {
        const res = await authApi.refresh();
        applySession(res);
        return res.accessToken;
      },
      onAuthFailure: clearSession,
    });
  }, [applySession, clearSession]);

  useEffect(() => {
    if (!hasSessionHint()) {
      return undefined;
    }
    let active = true;
    (async () => {
      try {
        const res = await authApi.refresh();
        if (active) {
          applySession(res);
        }
      } catch {
        if (active) {
          clearSession();
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    })();
    return () => {
      active = false;
    };
  }, [applySession, clearSession]);

  const login = useCallback(
    async (credentials) => {
      const res = await authApi.login(credentials);
      return applySession(res);
    },
    [applySession]
  );

  const googleLogin = useCallback(
    async (payload) => {
      const res = await authApi.googleLogin(payload);
      return applySession(res);
    },
    [applySession]
  );

  const register = useCallback(
    async (payload) => {
      const res = await authApi.register(payload);
      return applySession(res);
    },
    [applySession]
  );

  const logout = useCallback(async () => {
    try {
      await authApi.logout();
    } catch {
      // Ignore logout network errors
    } finally {
      clearSession();
    }
  }, [clearSession]);

  const value = useMemo(
    () => ({
      user,
      accessToken,
      loading,
      isAuthenticated: Boolean(user && accessToken),
      isInstructor: user?.role === ROLES.INSTRUCTOR,
      login,
      googleLogin,
      register,
      logout,
      refreshSession,
    }),
    [user, accessToken, loading, login, googleLogin, register, logout, refreshSession]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
