import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/authApi.js';
import { dashboardForRole, isTokenExpired } from '../utils/jwtHelper.js';

const AuthContext = createContext(null);

function loadStoredUser() {
  const token = localStorage.getItem('bank_token');
  const storedUser = localStorage.getItem('bank_user');
  const supportedRoles = ['ADMIN', 'USER', 'STAFF', 'MANAGER'];
  if (!token || !storedUser || isTokenExpired(token)) {
    localStorage.removeItem('bank_token');
    localStorage.removeItem('bank_user');
    return null;
  }
  try {
    const parsedUser = JSON.parse(storedUser);
    if (!supportedRoles.includes(parsedUser.role)) {
      localStorage.removeItem('bank_token');
      localStorage.removeItem('bank_user');
      return null;
    }
    return parsedUser;
  } catch {
    localStorage.removeItem('bank_token');
    localStorage.removeItem('bank_user');
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadStoredUser);

  useEffect(() => {
    const timer = window.setInterval(() => {
      const token = localStorage.getItem('bank_token');
      if (token && isTokenExpired(token)) {
        localStorage.removeItem('bank_token');
        localStorage.removeItem('bank_user');
        setUser(null);
      }
    }, 30000);
    return () => window.clearInterval(timer);
  }, []);

  const persistSession = (authResponse) => {
    const sessionUser = {
      id: authResponse.userId,
      username: authResponse.username,
      name: authResponse.name,
      role: authResponse.role,
      branchId: authResponse.branchId,
    };
    localStorage.setItem('bank_token', authResponse.token);
    localStorage.setItem('bank_user', JSON.stringify(sessionUser));
    setUser(sessionUser);
    return sessionUser;
  };

  const login = async (payload) => {
    const response = await authApi.login(payload);
    return persistSession(response);
  };

  const register = async (payload) => {
    const response = await authApi.register(payload);
    return persistSession(response);
  };

  const logout = () => {
    localStorage.removeItem('bank_token');
    localStorage.removeItem('bank_user');
    setUser(null);
  };

  const value = useMemo(
    () => ({
      user,
      login,
      register,
      logout,
      isAuthenticated: Boolean(user),
      homePath: user ? dashboardForRole(user.role) : '/login',
    }),
    [user]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
