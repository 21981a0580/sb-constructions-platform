import React, { createContext, useContext, useEffect, useState } from 'react';
import api from '../api/client';

export interface AuthUser {
  userId: string;
  fullName: string;
  email: string;
  roles: string[];
}

interface AuthContextValue {
  user: AuthUser | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  isCustomer: boolean;
  login: (email: string, password: string) => Promise<AuthUser>;
  register: (payload: { fullName: string; email: string; phone: string; password: string; address?: string; city?: string }) => Promise<AuthUser>;
  bootstrapAdmin: (payload: { fullName: string; email: string; password: string }) => Promise<AuthUser>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<AuthUser | null>(() => {
    const raw = localStorage.getItem('sb_user');
    return raw ? JSON.parse(raw) : null;
  });

  useEffect(() => {
    const onLogout = () => setUser(null);
    window.addEventListener('sb:logout', onLogout);
    return () => window.removeEventListener('sb:logout', onLogout);
  }, []);

  const persist = (data: any): AuthUser => {
    const u: AuthUser = { userId: data.userId, fullName: data.fullName, email: data.email, roles: data.roles || [] };
    localStorage.setItem('sb_access_token', data.accessToken);
    localStorage.setItem('sb_refresh_token', data.refreshToken);
    localStorage.setItem('sb_user', JSON.stringify(u));
    setUser(u);
    return u;
  };

  const login = async (email: string, password: string) => {
    const { data } = await api.post('/auth/login', { email, password });
    return persist(data);
  };

  const register = async (payload: { fullName: string; email: string; phone: string; password: string; address?: string; city?: string }) => {
    const { data } = await api.post('/auth/register', payload);
    return persist(data);
  };

  const bootstrapAdmin = async (payload: { fullName: string; email: string; password: string }) => {
    const { data } = await api.post('/auth/bootstrap-admin', payload);
    return persist(data);
  };

  const logout = async () => {
    const refreshToken = localStorage.getItem('sb_refresh_token');
    try {
      await api.post('/auth/logout', refreshToken ? { refreshToken } : {});
    } catch {
      // ignore network error on logout
    }
    localStorage.removeItem('sb_access_token');
    localStorage.removeItem('sb_refresh_token');
    localStorage.removeItem('sb_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: Boolean(user),
        isAdmin: Boolean(user?.roles.includes('ROLE_ADMIN')),
        isCustomer: Boolean(user?.roles.includes('ROLE_CUSTOMER')),
        login,
        register,
        bootstrapAdmin,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
};
