import { useState, type PropsWithChildren } from "react";
import { NavLink, useLocation } from "react-router-dom";
import {
  Activity,
  ArrowRightLeft,
  Bell,
  ChevronRight,
  Database,
  FileCheck2,
  History,
  LogOut,
  Menu,
  Moon,
  Plus,
  Settings,
  Sun,
  X,
} from "lucide-react";
import { useAuth } from "../auth";
import { cn } from "../lib/utils";
const nav = [
  ["/dashboard", "Visão geral", Activity],
  ["/connections", "Conexões", Database],
  ["/migrations/new", "Nova migração", ArrowRightLeft],
  ["/history", "Histórico", History],
  ["/reports", "Relatórios", FileCheck2],
  ["/settings", "Configurações", Settings],
] as const;
export function AppLayout({ children }: PropsWithChildren) {
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const [dark, setDark] = useState(() =>
    document.documentElement.classList.contains("dark"),
  );
  const location = useLocation();
  const title =
    nav.find(([path]) =>
      location.pathname.startsWith(path.replace("/new", "")),
    )?.[1] ?? "DataBridge";
  const theme = () => {
    document.documentElement.classList.toggle("dark");
    setDark((x) => !x);
  };
  return (
    <div className="min-h-screen bg-[#f4f7fb] text-slate-900 dark:bg-[#070d18] dark:text-slate-100">
      <aside
        className={cn(
          "fixed inset-y-0 left-0 z-40 flex w-72 flex-col border-r border-white/10 bg-[#08111f] text-slate-300 transition-transform lg:translate-x-0",
          open ? "translate-x-0" : "-translate-x-full",
        )}
      >
        <div className="flex h-20 items-center gap-3 border-b border-white/10 px-6">
          <div className="grid size-10 place-items-center rounded-xl bg-gradient-to-br from-cyan-300 to-blue-500 text-slate-950 shadow-lg shadow-cyan-500/20">
            <ArrowRightLeft className="size-5" />
          </div>
          <div>
            <p className="text-lg font-bold tracking-tight text-white">
              DataBridge
            </p>
            <p className="text-[11px] uppercase tracking-[.2em] text-cyan-300">
              Migration studio
            </p>
          </div>
          <button className="ml-auto lg:hidden" onClick={() => setOpen(false)}>
            <X />
          </button>
        </div>
        <nav className="flex-1 space-y-1 px-4 py-6">
          {nav.map(([path, label, Icon]) => (
            <NavLink
              key={path}
              to={path}
              onClick={() => setOpen(false)}
              className={({ isActive }) =>
                cn(
                  "flex items-center gap-3 rounded-xl px-3.5 py-3 text-sm font-medium hover:bg-white/5 hover:text-white",
                  isActive
                    ? "bg-cyan-400/10 text-cyan-300 ring-1 ring-cyan-300/10"
                    : "",
                )
              }
            >
              <Icon className="size-4.5" />
              {label}
              {path === "/migrations/new" && (
                <Plus className="ml-auto size-4" />
              )}
            </NavLink>
          ))}
        </nav>
        <div className="border-t border-white/10 p-4">
          <div className="mb-3 flex items-center gap-3 rounded-xl bg-white/5 p-3">
            <div className="grid size-9 place-items-center rounded-full bg-indigo-400/20 font-semibold text-indigo-200">
              {user?.name.charAt(0).toUpperCase()}
            </div>
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-medium text-white">
                {user?.name}
              </p>
              <p className="truncate text-xs text-slate-500">{user?.email}</p>
            </div>
          </div>
          <button
            onClick={logout}
            className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-sm hover:bg-white/5 hover:text-white"
          >
            <LogOut className="size-4" />
            Sair
          </button>
        </div>
      </aside>
      {open && (
        <button
          className="fixed inset-0 z-30 bg-black/50 lg:hidden"
          onClick={() => setOpen(false)}
          aria-label="Fechar menu"
        />
      )}
      <div className="lg:pl-72">
        <header className="glass sticky top-0 z-20 flex h-20 items-center border-b border-slate-200/70 px-4 dark:border-slate-800 lg:px-8">
          <button
            onClick={() => setOpen(true)}
            className="mr-3 rounded-lg p-2 lg:hidden"
          >
            <Menu />
          </button>
          <div>
            <div className="flex items-center gap-2 text-xs text-slate-500">
              <span>Workspace</span>
              <ChevronRight className="size-3" />
            </div>
            <h1 className="text-lg font-semibold">{title}</h1>
          </div>
          <div className="ml-auto flex items-center gap-2">
            <button
              onClick={theme}
              className="grid size-10 place-items-center rounded-xl border border-slate-200 bg-white hover:border-cyan-300 dark:border-slate-700 dark:bg-slate-900"
              aria-label="Alternar tema"
            >
              {dark ? <Sun className="size-4" /> : <Moon className="size-4" />}
            </button>
            <button className="relative grid size-10 place-items-center rounded-xl border border-slate-200 bg-white dark:border-slate-700 dark:bg-slate-900">
              <Bell className="size-4" />
              <span className="absolute right-2 top-2 size-1.5 rounded-full bg-cyan-400" />
            </button>
          </div>
        </header>
        <main className="mx-auto max-w-[1500px] p-4 lg:p-8">{children}</main>
      </div>
    </div>
  );
}
