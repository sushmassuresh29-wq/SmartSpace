import { createContext, useContext, useEffect, useState, ReactNode } from 'react';
import { api, User } from '../api/client';

type Auth = {
  user: User | null;
  ready: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
};

const C = createContext<Auth>({
  user: null,
  ready: false,
  login: async () => {},
  logout: () => {}
});

export const useAuth = () => useContext(C);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    localStorage.removeItem('smartspace-token');
    sessionStorage.removeItem('smartspace-token');
    setUser(null);
    setReady(true);
  }, []);

  const login = async (email: string, password: string) => {
    const response = await api.post('/auth/login', { email, password });
    localStorage.setItem('smartspace-token', response.data.accessToken);
    setUser(response.data.user);
    setReady(true);
  };

  const logout = () => {
    api.post('/auth/logout').catch(() => {});
    localStorage.removeItem('smartspace-token');
    sessionStorage.removeItem('smartspace-token');
    setUser(null);
    setReady(true);
  };

  return (
    <C.Provider value={{ user, ready, login, logout }}>
      {children}
    </C.Provider>
  );
}
