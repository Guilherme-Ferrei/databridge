import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import {
  ArrowRight,
  ArrowRightLeft,
  CheckCircle2,
  Database,
  GitCompareArrows,
  ShieldCheck,
} from "lucide-react";
import { Link, useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { useAuth } from "../auth";
import { post } from "../lib/api";
import type { User } from "../lib/types";
import { Button, Field, Input } from "../components/ui";
const loginSchema = z.object({
  email: z.email("Informe um e-mail válido"),
  password: z.string().min(1, "Informe sua senha"),
});
const registerSchema = loginSchema.extend({
  name: z.string().min(2, "Informe seu nome"),
  password: z.string().min(10, "Use pelo menos 10 caracteres"),
});
type Login = z.infer<typeof loginSchema>;
type Register = z.infer<typeof registerSchema>;
type Session = { token: string; user: User };
function Shell({
  children,
  title,
  subtitle,
}: {
  children: React.ReactNode;
  title: string;
  subtitle: string;
}) {
  return (
    <div className="grid min-h-screen bg-white lg:grid-cols-[1.05fr_.95fr] dark:bg-slate-950">
      <section className="grid-fade relative hidden overflow-hidden bg-[#08111f] p-12 text-white lg:flex lg:flex-col">
        <div className="absolute -left-28 top-24 size-96 rounded-full bg-blue-600/20 blur-3xl" />
        <div className="absolute bottom-0 right-0 size-96 rounded-full bg-cyan-400/10 blur-3xl" />
        <div className="relative flex items-center gap-3">
          <div className="grid size-11 place-items-center rounded-xl bg-cyan-300 text-slate-950">
            <ArrowRightLeft />
          </div>
          <div>
            <p className="text-xl font-bold">DataBridge</p>
            <p className="text-xs uppercase tracking-[.2em] text-cyan-300">
              Migration studio
            </p>
          </div>
        </div>
        <div className="relative my-auto max-w-xl">
          <div className="mb-8 inline-flex items-center gap-2 rounded-full border border-cyan-300/20 bg-cyan-300/10 px-3 py-1.5 text-xs text-cyan-200">
            <ShieldCheck className="size-3.5" />
            Dados protegidos de ponta a ponta
          </div>
          <h2 className="text-5xl font-semibold leading-[1.08] tracking-tight">
            Migre dados com <span className="text-cyan-300">clareza</span>, não
            com sorte.
          </h2>
          <p className="mt-6 max-w-lg text-lg leading-relaxed text-slate-400">
            Mapeie, simule, execute e valide migrações entre bancos com
            checkpoints auditáveis e zero erro silencioso.
          </p>
          <div className="mt-12 grid grid-cols-3 gap-4">
            {[
              [Database, "3 fontes"],
              [GitCompareArrows, "Mapeamento visual"],
              [CheckCircle2, "Validação real"],
            ].map(([Icon, label]) => (
              <div
                className="rounded-2xl border border-white/10 bg-white/5 p-4"
                key={String(label)}
              >
                {typeof Icon !== "string" && (
                  <Icon className="mb-3 size-5 text-cyan-300" />
                )}
                <p className="text-sm text-slate-300">{label as string}</p>
              </div>
            ))}
          </div>
        </div>
        <p className="relative text-xs text-slate-600">
          Projetado para ambientes de engenharia responsáveis.
        </p>
      </section>
      <section className="flex items-center justify-center p-6 lg:p-12">
        <div className="w-full max-w-md">
          <div className="mb-10 lg:hidden">
            <p className="text-xl font-bold">DataBridge</p>
          </div>
          <p className="mb-2 text-sm font-semibold text-cyan-600">BEM-VINDO</p>
          <h1 className="text-3xl font-semibold tracking-tight">{title}</h1>
          <p className="mt-2 text-slate-500">{subtitle}</p>
          {children}
        </div>
      </section>
    </div>
  );
}
export function LoginPage() {
  const { login } = useAuth();
  const nav = useNavigate();
  const [busy, setBusy] = useState(false);
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Login>({ resolver: zodResolver(loginSchema) });
  const submit = handleSubmit(async (data) => {
    setBusy(true);
    try {
      const session = await post<Session>("/api/auth/login", data);
      login(session.token, session.user);
      nav("/dashboard");
    } catch (e) {
      toast.error(e instanceof Error ? e.message : "Falha no login");
    } finally {
      setBusy(false);
    }
  });
  return (
    <Shell
      title="Acesse seu workspace"
      subtitle="Continue de onde sua última migração parou."
    >
      <form onSubmit={submit} className="mt-8 space-y-5">
        <Field label="E-mail" error={errors.email?.message}>
          <Input
            type="email"
            placeholder="voce@empresa.com"
            {...register("email")}
          />
        </Field>
        <Field label="Senha" error={errors.password?.message}>
          <Input
            type="password"
            placeholder="••••••••••"
            {...register("password")}
          />
        </Field>
        <Button
          loading={busy}
          className="h-12 w-full bg-[#101d33] text-white hover:bg-[#182a47]"
        >
          Entrar no DataBridge
          <ArrowRight className="size-4" />
        </Button>
      </form>
      <p className="mt-7 text-center text-sm text-slate-500">
        Ainda não tem acesso?{" "}
        <Link
          className="font-semibold text-cyan-700 hover:underline"
          to="/register"
        >
          Criar conta
        </Link>
      </p>
    </Shell>
  );
}
export function RegisterPage() {
  const { login } = useAuth();
  const nav = useNavigate();
  const [busy, setBusy] = useState(false);
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Register>({ resolver: zodResolver(registerSchema) });
  const submit = handleSubmit(async (data) => {
    setBusy(true);
    try {
      const session = await post<Session>("/api/auth/register", data);
      login(session.token, session.user);
      nav("/dashboard");
    } catch (e) {
      toast.error(e instanceof Error ? e.message : "Falha no cadastro");
    } finally {
      setBusy(false);
    }
  });
  return (
    <Shell
      title="Crie seu workspace"
      subtitle="Comece a modelar sua primeira migração segura."
    >
      <form onSubmit={submit} className="mt-8 space-y-5">
        <Field label="Nome" error={errors.name?.message}>
          <Input placeholder="Seu nome" {...register("name")} />
        </Field>
        <Field label="E-mail" error={errors.email?.message}>
          <Input
            type="email"
            placeholder="voce@empresa.com"
            {...register("email")}
          />
        </Field>
        <Field
          label="Senha"
          hint="Mínimo de 10 caracteres"
          error={errors.password?.message}
        >
          <Input type="password" {...register("password")} />
        </Field>
        <Button
          loading={busy}
          className="h-12 w-full bg-cyan-400 text-slate-950 hover:bg-cyan-300"
        >
          Criar conta
          <ArrowRight className="size-4" />
        </Button>
      </form>
      <p className="mt-7 text-center text-sm text-slate-500">
        Já possui conta?{" "}
        <Link className="font-semibold text-cyan-700" to="/login">
          Fazer login
        </Link>
      </p>
    </Shell>
  );
}
