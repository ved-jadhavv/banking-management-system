import { createContext, useContext, useMemo, useState } from "react";
import * as authApi from "../api/authApi";
import { setAccessToken } from "../api/client";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(null);
  const [user, setUser] = useState(null);

  async function login(credentials) {
    const result = await authApi.login(credentials);
    setAccessToken(result.accessToken);
    setToken(result.accessToken);
    setUser({ id: result.userId, fullName: result.fullName, email: result.email, role: result.role });
    return result;
  }

  async function register(details) {
    const result = await authApi.register(details);
    setAccessToken(result.accessToken);
    setToken(result.accessToken);
    setUser({ id: result.userId, fullName: result.fullName, email: result.email, role: result.role });
    return result;
  }

  function logout() {
    setAccessToken(null);
    setToken(null);
    setUser(null);
  }

  const value = useMemo(() => ({ token, user, isAuthenticated: Boolean(token), login, register, logout }), [token, user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used inside AuthProvider");
  return context;
}
