import { useQuery } from "@tanstack/react-query";
import {
  ArrowRight,
  ArrowRightLeft,
  CheckCircle2,
  CircleAlert,
  Clock3,
  Database,
  Plus,
  Rows3,
  type LucideIcon,
} from "lucide-react";
import { Link } from "react-router-dom";
import { api } from "../lib/api";
import type { Connection, Dashboard } from "../lib/types";
import { number, date } from "../lib/utils";
import { Badge, Card, Empty } from "../components/ui";
const tone = (s: string) =>
  s === "COMPLETED"
    ? "green"
    : s.includes("ERROR") || s === "FAILED"
      ? "red"
      : s === "RUNNING"
        ? "cyan"
        : "amber";
export function DashboardPage() {
  const { data, isLoading } = useQuery({
    queryKey: ["dashboard"],
    queryFn: () => api<Dashboard>("/api/dashboard"),
    refetchInterval: 5000,
  });
  const { data: connections = [] } = useQuery({
    queryKey: ["connections"],
    queryFn: () => api<Connection[]>("/api/connections"),
  });
  const stats: [string, number, LucideIcon, string][] = [
    [
      "Migrações concluídas",
      data?.completed ?? 0,
      CheckCircle2,
      "text-emerald-500",
    ],
    ["Falhas identificadas", data?.failed ?? 0, CircleAlert, "text-rose-500"],
    ["Registros processados", data?.processed ?? 0, Rows3, "text-blue-500"],
    ["Registros rejeitados", data?.rejected ?? 0, Clock3, "text-amber-500"],
  ];
  return (
    <div className="space-y-7">
      <section className="relative overflow-hidden rounded-3xl bg-[#0b172a] p-7 text-white shadow-xl lg:p-9">
        <div className="absolute inset-0 grid-fade opacity-50" />
        <div className="absolute -right-20 -top-40 size-96 rounded-full bg-cyan-400/10 blur-3xl" />
        <div className="relative flex flex-col gap-6 md:flex-row md:items-center md:justify-between">
          <div>
            <p className="mb-3 text-xs font-semibold uppercase tracking-[.2em] text-cyan-300">
              Centro de controle
            </p>
            <h2 className="max-w-2xl text-3xl font-semibold tracking-tight lg:text-4xl">
              Seus dados, em movimento.
              <br />
              <span className="text-slate-400">Cada etapa sob controle.</span>
            </h2>
            <p className="mt-4 text-sm text-slate-400">
              {connections.length} conexões configuradas · {data?.plans ?? 0}{" "}
              planos salvos
            </p>
          </div>
          <Link
            to="/migrations/new"
            className="inline-flex h-12 items-center justify-center gap-2 rounded-xl bg-cyan-300 px-5 font-semibold text-slate-950 hover:bg-cyan-200"
          >
            <Plus className="size-4" />
            Nova migração
          </Link>
        </div>
      </section>
      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {stats.map(([label, value, Icon, color]) => (
          <Card key={label as string} className="p-5">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-sm text-slate-500">{label as string}</p>
                <p className="mt-2 text-3xl font-semibold tracking-tight">
                  {isLoading ? "—" : number(value as number)}
                </p>
              </div>
              <div className="rounded-xl bg-slate-50 p-3 dark:bg-slate-800">
                <Icon className={`size-5 ${color}`} />
              </div>
            </div>
          </Card>
        ))}
      </section>
      <section className="grid gap-6 xl:grid-cols-[1.5fr_.8fr]">
        <Card>
          <div className="mb-5 flex items-center justify-between">
            <div>
              <h3 className="font-semibold">Atividade recente</h3>
              <p className="text-sm text-slate-500">
                Execuções e resultados mais recentes
              </p>
            </div>
            <Link to="/history" className="text-sm font-semibold text-cyan-700">
              Ver histórico
            </Link>
          </div>
          {!data?.recentRuns.length ? (
            <Empty
              icon={<ArrowRightLeft />}
              title="Nenhuma migração executada"
              text="Crie um plano e rode uma simulação antes da primeira execução."
            />
          ) : (
            <div className="divide-y divide-slate-100 dark:divide-slate-800">
              {data.recentRuns.map((run) => (
                <div key={run.id} className="flex items-center gap-4 py-4">
                  <div className="grid size-10 place-items-center rounded-xl bg-indigo-50 text-indigo-600 dark:bg-indigo-500/10">
                    <ArrowRightLeft className="size-4" />
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-sm font-semibold">
                      {run.planName}
                    </p>
                    <p className="text-xs text-slate-500">
                      {date(run.startedAt)} · {number(run.processedRecords)}{" "}
                      registros
                    </p>
                  </div>
                  <Badge tone={tone(run.status)}>
                    {run.status.replaceAll("_", " ")}
                  </Badge>
                </div>
              ))}
            </div>
          )}
        </Card>
        <Card>
          <h3 className="font-semibold">Conexões</h3>
          <p className="mb-5 text-sm text-slate-500">
            Ambientes prontos para uso
          </p>
          <div className="space-y-3">
            {connections.slice(0, 5).map((c) => (
              <div
                key={c.id}
                className="flex items-center gap-3 rounded-xl border border-slate-100 p-3 dark:border-slate-800"
              >
                <div className="grid size-9 place-items-center rounded-lg bg-slate-100 dark:bg-slate-800">
                  <Database className="size-4" />
                </div>
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm font-medium">{c.name}</p>
                  <p className="text-xs text-slate-500">
                    {c.engine} · {c.purpose}
                  </p>
                </div>
                <span className="size-2 rounded-full bg-emerald-400" />
              </div>
            ))}
            <Link
              to="/connections"
              className="flex items-center justify-center gap-2 rounded-xl border border-dashed border-slate-300 py-3 text-sm font-medium text-slate-500 hover:border-cyan-400 hover:text-cyan-700 dark:border-slate-700"
            >
              Gerenciar conexões
              <ArrowRight className="size-4" />
            </Link>
          </div>
        </Card>
      </section>
    </div>
  );
}
