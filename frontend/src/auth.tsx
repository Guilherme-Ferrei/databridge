/* eslint-disable react-refresh/only-export-components -- provider and its required hook intentionally share one module */
import {
  createContext,
  useContext,
  useState,
  type PropsWithChildren,
} from "react";
import type { User } from "./lib/types";
type Auth = {
  user: User | null;
  login: (token: string, user: User) => void;
  logout: () => void;
};
const Context = createContext<Auth | null>(null);
export function AuthProvider({ children }: PropsWithChildren) {
  const [user, setUser] = useState<User | null>(() => {
    try {
      return JSON.parse(sessionStorage.getItem("databridge_user") ?? "null");
    } catch {
      return null;
    }
  });
  const login = (token: string, next: User) => {
    sessionStorage.setItem("databridge_token", token);
    sessionStorage.setItem("databridge_user", JSON.stringify(next));
    setUser(next);
  };
  const logout = () => {
    sessionStorage.removeItem("databridge_token");
    sessionStorage.removeItem("databridge_user");
    setUser(null);
  };
  return (
    <Context.Provider value={{ user, login, logout }}>
      {children}
    </Context.Provider>
  );
}
export const useAuth = () => {
  const value = useContext(Context);
  if (!value) throw new Error("AuthProvider missing");
  return value;
};
