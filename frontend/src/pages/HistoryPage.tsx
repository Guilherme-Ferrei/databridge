import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  ArrowRightLeft,
  CheckCircle2,
  CircleAlert,
  Clock3,
  FileCheck2,
  LoaderCircle,
  RotateCcw,
  Square,
} from "lucide-react";
import { toast } from "sonner";
import { api, post } from "../lib/api";
import type { Run } from "../lib/types";
import { date, number } from "../lib/utils";
import { Badge, Button, Card, Empty } from "../components/ui";
const tone = (s: string) =>
  s === "COMPLETED"
    ? "green"
    : s === "FAILED" || s.includes("ERROR")
      ? "red"
      : s === "RUNNING"
        ? "cyan"
        : "amber";
export function HistoryPage({ reports = false }: { reports?: boolean }) {
  const qc = useQueryClient();
  const { data = [], isLoading } = useQuery({
    queryKey: ["runs"],
    queryFn: () => api<Run[]>("/api/runs"),
    refetchInterval: 3000,
  });
  const action = useMutation({
    mutationFn: ({ id, type }: { id: string; type: "cancel" | "resume" }) =>
      post(`/api/runs/${id}/${type}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["runs"] }),
    onError: (e) => toast.error(e.message),
  });
  if (isLoading)
    return (
      <div className="grid min-h-96 place-items-center">
        <LoaderCircle className="animate-spin" />
      </div>
    );
  return (
    <div className="space-y-6">
      <div>
        <p className="text-sm font-medium text-cyan-700">
          {reports ? "VALIDAÇÃO" : "OPERAÇÕES"}
        </p>
        <h2 className="mt-1 text-2xl font-semibold">
          {reports ? "Relatórios de divergência" : "Histórico de execuções"}
        </h2>
        <p className="mt-1 text-sm text-slate-500">
          {reports
            ? "Compare contagens, rejeições e integridade após cada migração."
            : "Acompanhe progresso, falhas, cancelamentos e retomadas."}
        </p>
      </div>
      {!data.length ? (
        <Card>
          <Empty
            icon={reports ? <FileCheck2 /> : <Clock3 />}
            title="Nenhuma execução encontrada"
            text="Os resultados aparecerão aqui após iniciar uma migração."
          />
        </Card>
      ) : (
        <div className="space-y-4">
          {data.map((run) => {
            const progress = run.totalRecords
              ? Math.min(
                  100,
                  Math.round(
                    ((run.processedRecords + run.rejectedRecords) /
                      run.totalRecords) *
                      100,
                  ),
                )
              : 0;
            return (
              <Card key={run.id} className="p-0">
                <div className="flex flex-col gap-4 p-5 lg:flex-row lg:items-center">
                  <div className="grid size-11 shrink-0 place-items-center rounded-xl bg-indigo-50 text-indigo-600 dark:bg-indigo-500/10">
                    <ArrowRightLeft className="size-5" />
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <h3 className="font-semibold">{run.planName}</h3>
                      <Badge tone={tone(run.status)}>
                        {run.status.replaceAll("_", " ")}
                      </Badge>
                    </div>
                    <p className="mt-1 text-xs text-slate-500">
                      Início: {date(run.startedAt)} · Fim:{" "}
                      {date(run.finishedAt)}
                    </p>
                  </div>
                  <div className="grid grid-cols-3 gap-6 text-center">
                    <div>
                      <p className="text-lg font-semibold">
                        {number(run.processedRecords)}
                      </p>
                      <p className="text-[10px] uppercase text-slate-500">
                        Processados
                      </p>
                    </div>
                    <div>
                      <p className="text-lg font-semibold text-rose-500">
                        {number(run.rejectedRecords)}
                      </p>
                      <p className="text-[10px] uppercase text-slate-500">
                        Rejeitados
                      </p>
                    </div>
                    <div>
                      <p className="text-lg font-semibold">{progress}%</p>
                      <p className="text-[10px] uppercase text-slate-500">
                        Progresso
                      </p>
                    </div>
                  </div>
                  {!reports && (
                    <div className="flex gap-2">
                      {run.status === "RUNNING" && (
                        <Button
                          onClick={() =>
                            action.mutate({ id: run.id, type: "cancel" })
                          }
                          className="bg-rose-50 text-rose-600 hover:bg-rose-100"
                        >
                          <Square className="size-3" />
                          Cancelar
                        </Button>
                      )}
                      {["FAILED", "CANCELLED"].includes(run.status) && (
                        <Button
                          onClick={() =>
                            action.mutate({ id: run.id, type: "resume" })
                          }
                        >
                          <RotateCcw className="size-3" />
                          Retomar
                        </Button>
                      )}
                    </div>
                  )}
                </div>
                <div className="h-1 bg-slate-100 dark:bg-slate-800">
                  <div
                    className={`h-full ${run.status === "FAILED" ? "bg-rose-500" : "bg-cyan-400"}`}
                    style={{ width: `${progress}%` }}
                  />
                </div>
                {run.errorSummary && (
                  <div className="flex gap-2 border-t border-rose-100 bg-rose-50 px-5 py-3 text-xs text-rose-700 dark:border-rose-900 dark:bg-rose-950/20">
                    <CircleAlert className="size-4" />
                    {run.errorSummary}
                  </div>
                )}
                {reports && run.status.startsWith("COMPLETED") && (
                  <div className="flex items-center gap-2 border-t border-emerald-100 bg-emerald-50 px-5 py-3 text-xs text-emerald-700 dark:border-emerald-900 dark:bg-emerald-950/20">
                    <CheckCircle2 className="size-4" />
                    Validação concluída · relatório persistido nesta execução
                  </div>
                )}
              </Card>
            );
          })}
        </div>
      )}
    </div>
  );
}
