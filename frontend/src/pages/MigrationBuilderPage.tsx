/* eslint-disable react-hooks/set-state-in-effect -- hydrate controlled fields after the saved plan query resolves */
import { useEffect, useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  CircleAlert,
  Database,
  GitCompareArrows,
  LoaderCircle,
  Play,
  Save,
  Table2,
  WandSparkles,
} from "lucide-react";
import { useNavigate, useParams } from "react-router-dom";
import { toast } from "sonner";
import { api, post } from "../lib/api";
import type {
  ColumnInfo,
  ColumnRule,
  Connection,
  DatabaseSchema,
  Plan,
  TableInfo,
  TableRule,
} from "../lib/types";
import { Badge, Button, Card, Field, Input, Select } from "../components/ui";
import { number } from "../lib/utils";
type Simulation = {
  tables: {
    order: number;
    source: string;
    destination: string;
    estimatedRecords: number;
    mappedColumns: number;
    risks: Risk[];
  }[];
  estimatedRecords: number;
  risks: Risk[];
  executable: boolean;
  executionPlan: string[];
};
type Risk = { severity: string; code: string; message: string };
const steps = ["Conexões", "Tabelas", "Mapeamento", "Simulação", "Execução"];
const pgType = (c: ColumnInfo) => {
  const t = c.databaseType.toUpperCase();
  if (t.includes("INT")) return t.includes("BIG") ? "BIGINT" : "INTEGER";
  if (t.includes("BOOL")) return "BOOLEAN";
  if (t.includes("DATE") && !t.includes("TIME")) return "DATE";
  if (t.includes("TIME"))
    return t.includes("ZONE") ? "TIMESTAMPTZ" : "TIMESTAMP";
  if (t.includes("DECIMAL") || t.includes("NUMERIC")) return "NUMERIC";
  if (t.includes("DOUBLE") || t.includes("FLOAT") || t.includes("REAL"))
    return "DOUBLE PRECISION";
  if (t.includes("UUID")) return "UUID";
  if (t.includes("JSON")) return "JSONB";
  if (t.includes("BLOB") || t.includes("BINARY") || t.includes("BYTEA"))
    return "BYTEA";
  return "TEXT";
};
const mapColumn = (c: ColumnInfo): ColumnRule => ({
  sourceColumn: c.name,
  destinationColumn: c.name,
  destinationType: pgType(c),
  nullable: c.nullable,
  defaultValue: null,
  transforms: [],
  ignored: false,
});
export function MigrationBuilderPage() {
  const { id } = useParams();
  const nav = useNavigate();
  const qc = useQueryClient();
  const [step, setStep] = useState(0);
  const [name, setName] = useState("");
  const [sourceId, setSourceId] = useState("");
  const [destinationId, setDestinationId] = useState("");
  const [tables, setTables] = useState<TableRule[]>([]);
  const [policy, setPolicy] = useState("FAIL");
  const [batchSize, setBatchSize] = useState(500);
  const [simulation, setSimulation] = useState<Simulation | null>(null);
  const { data: connections = [] } = useQuery({
    queryKey: ["connections"],
    queryFn: () => api<Connection[]>("/api/connections"),
  });
  const { data: plans = [] } = useQuery({
    queryKey: ["plans"],
    queryFn: () => api<Plan[]>("/api/plans"),
  });
  const plan = plans.find((x) => x.id === id);
  useEffect(() => {
    if (plan) {
      setName(plan.name);
      setSourceId(plan.sourceId);
      setDestinationId(plan.destinationId);
      setPolicy(plan.duplicatePolicy);
      setBatchSize(plan.batchSize);
      setTables(plan.mapping.tables);
    }
  }, [plan]);
  const { data: schema, isFetching: schemaLoading } = useQuery({
    queryKey: ["schema", sourceId],
    queryFn: () => api<DatabaseSchema>(`/api/connections/${sourceId}/schema`),
    enabled: !!sourceId,
  });
  const available = useMemo(
    () => schema?.schemas.flatMap((s) => s.tables) ?? [],
    [schema],
  );
  const save = useMutation({
    mutationFn: () =>
      api<Plan>(id ? `/api/plans/${id}` : "/api/plans", {
        method: id ? "PUT" : "POST",
        body: JSON.stringify({
          name,
          sourceId,
          destinationId,
          duplicatePolicy: policy,
          batchSize,
          mapping: { tables },
        }),
      }),
    onSuccess: (p) => {
      toast.success("Plano salvo");
      qc.invalidateQueries({ queryKey: ["plans"] });
      if (!id) nav(`/migrations/${p.id}`, { replace: true });
      setStep(3);
    },
    onError: (e) => toast.error(e.message),
  });
  const simulate = useMutation({
    mutationFn: (planId: string) =>
      post<Simulation>(`/api/plans/${planId}/simulate`),
    onSuccess: (r) => {
      setSimulation(r);
      setStep(3);
    },
    onError: (e) => toast.error(e.message),
  });
  const execute = useMutation({
    mutationFn: (planId: string) => post(`/api/plans/${planId}/execute`),
    onSuccess: () => {
      toast.success("Migração iniciada");
      setStep(4);
      qc.invalidateQueries({ queryKey: ["dashboard"] });
    },
    onError: (e) => toast.error(e.message),
  });
  const toggleTable = (table: TableInfo) => {
    const exists = tables.find(
      (x) => x.sourceSchema === table.schema && x.sourceTable === table.name,
    );
    setTables(
      exists
        ? tables.filter((x) => x !== exists)
        : [
            ...tables,
            {
              sourceSchema: table.schema,
              sourceTable: table.name,
              destinationSchema: "public",
              destinationTable: table.name,
              createDestination: true,
              conflictColumns: table.primaryKey,
              columns: table.columns.map(mapColumn),
            },
          ],
    );
  };
  const canNext =
    step === 0
      ? !!sourceId && !!destinationId && !!name
      : step === 1
        ? tables.length > 0
        : true;
  const persist = () => save.mutate();
  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
        <div>
          <p className="text-sm font-medium text-cyan-700">
            MIGRATION WORKFLOW
          </p>
          <h2 className="mt-1 text-2xl font-semibold">
            {id ? name || "Editar migração" : "Nova migração"}
          </h2>
        </div>
        <div className="flex items-center gap-1 overflow-x-auto rounded-2xl border border-slate-200 bg-white p-1.5 dark:border-slate-800 dark:bg-slate-900">
          {steps.map((label, i) => (
            <button
              key={label}
              onClick={() => id && i <= 3 && setStep(i)}
              className={`flex items-center gap-2 whitespace-nowrap rounded-xl px-3 py-2 text-xs font-semibold ${step === i ? "bg-[#101d33] text-white shadow-sm dark:bg-cyan-400 dark:text-slate-950" : i < step ? "text-emerald-600" : "text-slate-400"}`}
            >
              <span className="grid size-5 place-items-center rounded-full bg-current/10">
                {i < step ? <CheckCircle2 className="size-3" /> : i + 1}
              </span>
              {label}
            </button>
          ))}
        </div>
      </div>
      {step === 0 && (
        <Card className="p-6 lg:p-8">
          <div className="mx-auto max-w-4xl">
            <div className="mb-7">
              <h3 className="text-xl font-semibold">Defina o fluxo de dados</h3>
              <p className="text-sm text-slate-500">
                Escolha uma origem somente leitura e um destino PostgreSQL.
              </p>
            </div>
            <div className="grid gap-6 md:grid-cols-2">
              <Field label="Nome do plano">
                <Input
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  placeholder="Clientes do ERP para Analytics"
                />
              </Field>
              <div />
              <ConnectionPicker
                label="Origem"
                value={sourceId}
                setValue={setSourceId}
                items={connections.filter((x) => x.purpose === "SOURCE")}
                icon={<Database />}
              />
              <div className="hidden items-center justify-center md:flex">
                <ArrowRight className="absolute size-5 translate-x-[calc(-50%-0.75rem)] text-cyan-500" />
              </div>
              <ConnectionPicker
                label="Destino"
                value={destinationId}
                setValue={setDestinationId}
                items={connections.filter((x) => x.purpose === "DESTINATION")}
                icon={<Database />}
              />
              <div className="grid gap-5 sm:grid-cols-2 md:col-span-2">
                <Field label="Política de duplicidade">
                  <Select
                    value={policy}
                    onChange={(e) => setPolicy(e.target.value)}
                  >
                    <option value="FAIL">Falhar e registrar</option>
                    <option value="SKIP">Ignorar existentes</option>
                    <option value="UPSERT">Atualizar existentes</option>
                  </Select>
                </Field>
                <Field label="Tamanho do lote">
                  <Input
                    type="number"
                    min={10}
                    max={10000}
                    value={batchSize}
                    onChange={(e) => setBatchSize(Number(e.target.value))}
                  />
                </Field>
              </div>
            </div>
          </div>
        </Card>
      )}
      {step === 1 && (
        <Card className="p-6">
          <div className="mb-6 flex items-center justify-between">
            <div>
              <h3 className="text-xl font-semibold">Selecione as tabelas</h3>
              <p className="text-sm text-slate-500">
                O catálogo é lido diretamente da origem.
              </p>
            </div>
            <Badge tone="cyan">{tables.length} selecionadas</Badge>
          </div>
          {schemaLoading ? (
            <div className="grid min-h-72 place-items-center">
              <LoaderCircle className="animate-spin text-cyan-500" />
            </div>
          ) : (
            <div className="grid gap-3 lg:grid-cols-2">
              {available.map((t) => {
                const selected = tables.some(
                  (x) =>
                    x.sourceSchema === t.schema && x.sourceTable === t.name,
                );
                return (
                  <button
                    key={`${t.schema}.${t.name}`}
                    onClick={() => toggleTable(t)}
                    className={`flex items-center gap-4 rounded-2xl border p-4 text-left ${selected ? "border-cyan-400 bg-cyan-50/60 ring-2 ring-cyan-400/10 dark:bg-cyan-400/5" : "border-slate-200 hover:border-slate-300 dark:border-slate-800"}`}
                  >
                    <div
                      className={`grid size-11 place-items-center rounded-xl ${selected ? "bg-cyan-400 text-slate-950" : "bg-slate-100 dark:bg-slate-800"}`}
                    >
                      <Table2 className="size-5" />
                    </div>
                    <div className="min-w-0 flex-1">
                      <p className="font-semibold">{t.name}</p>
                      <p className="text-xs text-slate-500">
                        {t.schema} · {number(t.estimatedRows)} registros ·{" "}
                        {t.columns.length} campos
                      </p>
                    </div>
                    {selected && (
                      <CheckCircle2 className="size-5 text-cyan-600" />
                    )}
                  </button>
                );
              })}
            </div>
          )}
        </Card>
      )}
      {step === 2 && (
        <div className="space-y-5">
          {tables.map((table, ti) => (
            <Card
              key={`${table.sourceSchema}.${table.sourceTable}`}
              className="overflow-hidden p-0"
            >
              <div className="flex flex-col gap-4 border-b border-slate-200 bg-slate-50/60 p-5 dark:border-slate-800 dark:bg-slate-900 sm:flex-row sm:items-center">
                <div className="flex items-center gap-3">
                  <div className="rounded-lg bg-indigo-100 p-2 text-indigo-600 dark:bg-indigo-500/10">
                    <GitCompareArrows className="size-4" />
                  </div>
                  <div>
                    <p className="text-sm font-semibold">
                      {table.sourceSchema}.{table.sourceTable}
                    </p>
                    <p className="text-xs text-slate-500">
                      {table.columns.filter((x) => !x.ignored).length} campos
                      mapeados
                    </p>
                  </div>
                </div>
                <ArrowRight className="hidden size-4 text-slate-400 sm:block" />
                <div className="flex flex-1 gap-2">
                  <Input
                    value={table.destinationSchema}
                    onChange={(e) =>
                      editTable(ti, { destinationSchema: e.target.value })
                    }
                    className="max-w-28"
                  />
                  <Input
                    value={table.destinationTable}
                    onChange={(e) =>
                      editTable(ti, { destinationTable: e.target.value })
                    }
                  />
                </div>
                <label className="flex items-center gap-2 whitespace-nowrap text-xs">
                  <input
                    type="checkbox"
                    checked={table.createDestination}
                    onChange={(e) =>
                      editTable(ti, { createDestination: e.target.checked })
                    }
                  />
                  Criar se faltar
                </label>
              </div>
              <div className="overflow-x-auto scrollbar">
                <table className="w-full min-w-[980px] text-left text-sm">
                  <thead className="bg-slate-50 text-[11px] uppercase tracking-wider text-slate-500 dark:bg-slate-900">
                    <tr>
                      <th className="px-5 py-3">Usar</th>
                      <th className="px-3 py-3">Campo origem</th>
                      <th className="px-3 py-3">Campo destino</th>
                      <th className="px-3 py-3">Tipo destino</th>
                      <th className="px-3 py-3">Transformação</th>
                      <th className="px-3 py-3">Padrão</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                    {table.columns.map((col, ci) => (
                      <tr
                        key={col.sourceColumn}
                        className={col.ignored ? "opacity-40" : ""}
                      >
                        <td className="px-5 py-3">
                          <input
                            type="checkbox"
                            checked={!col.ignored}
                            onChange={(e) =>
                              editColumn(ti, ci, { ignored: !e.target.checked })
                            }
                          />
                        </td>
                        <td className="px-3 py-3 font-medium">
                          {col.sourceColumn}
                        </td>
                        <td className="px-3 py-3">
                          <Input
                            className="h-9"
                            value={col.destinationColumn}
                            onChange={(e) =>
                              editColumn(ti, ci, {
                                destinationColumn: e.target.value,
                              })
                            }
                          />
                        </td>
                        <td className="px-3 py-3">
                          <Select
                            className="h-9"
                            value={col.destinationType}
                            onChange={(e) =>
                              editColumn(ti, ci, {
                                destinationType: e.target.value,
                              })
                            }
                          >
                            {[
                              "TEXT",
                              "VARCHAR",
                              "INTEGER",
                              "BIGINT",
                              "NUMERIC",
                              "DOUBLE PRECISION",
                              "BOOLEAN",
                              "DATE",
                              "TIME",
                              "TIMESTAMP",
                              "TIMESTAMPTZ",
                              "UUID",
                              "JSONB",
                              "BYTEA",
                            ].map((x) => (
                              <option key={x}>{x}</option>
                            ))}
                          </Select>
                        </td>
                        <td className="px-3 py-3">
                          <Select
                            className="h-9"
                            value={col.transforms[0]?.type ?? ""}
                            onChange={(e) =>
                              editColumn(ti, ci, {
                                transforms: e.target.value
                                  ? [{ type: e.target.value }]
                                  : [],
                              })
                            }
                          >
                            <option value="">Nenhuma</option>
                            {[
                              "TRIM",
                              "UPPERCASE",
                              "LOWERCASE",
                              "BOOLEAN_NORMALIZE",
                              "NUMBER_NORMALIZE",
                              "DEFAULT_IF_NULL",
                            ].map((x) => (
                              <option key={x}>{x}</option>
                            ))}
                          </Select>
                        </td>
                        <td className="px-3 py-3">
                          <Input
                            className="h-9"
                            value={col.defaultValue ?? ""}
                            onChange={(e) =>
                              editColumn(ti, ci, {
                                defaultValue: e.target.value || null,
                              })
                            }
                          />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>
          ))}
        </div>
      )}
      {step === 3 && (
        <div className="grid gap-6 xl:grid-cols-[1.4fr_.8fr]">
          <Card>
            <div className="flex items-start justify-between">
              <div>
                <p className="text-sm font-semibold text-cyan-700">DRY RUN</p>
                <h3 className="mt-1 text-xl font-semibold">
                  Resultado da simulação
                </h3>
              </div>
              {simulation && (
                <Badge tone={simulation.executable ? "green" : "red"}>
                  {simulation.executable ? "PRONTA" : "BLOQUEADA"}
                </Badge>
              )}
            </div>
            {!simulation ? (
              <div className="grid min-h-80 place-items-center text-center">
                <div>
                  <div className="mx-auto mb-4 grid size-14 place-items-center rounded-2xl bg-cyan-50 text-cyan-600 dark:bg-cyan-500/10">
                    <WandSparkles />
                  </div>
                  <h4 className="font-semibold">
                    Valide antes de mover qualquer registro
                  </h4>
                  <p className="mt-1 text-sm text-slate-500">
                    A simulação não modifica o destino.
                  </p>
                  <Button
                    className="mt-5"
                    loading={simulate.isPending}
                    onClick={() => (id ? simulate.mutate(id) : persist())}
                  >
                    Executar simulação
                  </Button>
                </div>
              </div>
            ) : (
              <div className="mt-6 space-y-4">
                <div className="rounded-2xl bg-[#0b172a] p-5 text-white">
                  <p className="text-sm text-slate-400">Registros estimados</p>
                  <p className="mt-1 text-3xl font-semibold">
                    {number(simulation.estimatedRecords)}
                  </p>
                </div>
                {simulation.tables.map((t) => (
                  <div
                    key={t.order}
                    className="rounded-xl border border-slate-200 p-4 dark:border-slate-800"
                  >
                    <div className="flex justify-between gap-4">
                      <div>
                        <p className="font-medium">{t.source}</p>
                        <p className="text-xs text-slate-500">
                          → {t.destination}
                        </p>
                      </div>
                      <span className="text-sm font-semibold">
                        {number(t.estimatedRecords)}
                      </span>
                    </div>
                    {t.risks.map((r) => (
                      <p className="mt-3 flex gap-2 text-xs text-amber-600">
                        <CircleAlert className="size-4" />
                        {r.message}
                      </p>
                    ))}
                  </div>
                ))}
              </div>
            )}
          </Card>
          <div className="space-y-6">
            <Card>
              <h3 className="font-semibold">Plano de execução</h3>
              <ol className="mt-4 space-y-4">
                {(
                  simulation?.executionPlan ?? [
                    "Salvar o mapeamento",
                    "Executar a simulação",
                    "Revisar riscos",
                    "Autorizar a execução",
                  ]
                ).map((x, i) => (
                  <li className="flex gap-3 text-sm" key={x}>
                    <span className="grid size-6 shrink-0 place-items-center rounded-full bg-slate-100 text-xs font-semibold dark:bg-slate-800">
                      {i + 1}
                    </span>
                    <span className="pt-0.5 text-slate-600 dark:text-slate-300">
                      {x}
                    </span>
                  </li>
                ))}
              </ol>
            </Card>
            {simulation && (
              <Card>
                <h3 className="font-semibold">Riscos encontrados</h3>
                <div className="mt-4 space-y-3">
                  {!simulation.risks.length ? (
                    <div className="flex items-center gap-3 text-sm text-emerald-600">
                      <CheckCircle2 className="size-5" />
                      Nenhum risco identificado
                    </div>
                  ) : (
                    simulation.risks.map((r, i) => (
                      <div key={i} className="flex gap-3 text-sm">
                        <CircleAlert
                          className={
                            r.severity === "BLOCKING"
                              ? "text-rose-500"
                              : "text-amber-500"
                          }
                        />
                        <div>
                          <p className="font-medium">{r.code}</p>
                          <p className="text-xs text-slate-500">{r.message}</p>
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </Card>
            )}
          </div>
        </div>
      )}
      {step === 4 && (
        <Card className="grid min-h-[430px] place-items-center text-center">
          <div>
            <div className="mx-auto grid size-20 place-items-center rounded-full bg-emerald-50 text-emerald-600 dark:bg-emerald-500/10">
              <Play className="size-8" />
            </div>
            <h3 className="mt-6 text-2xl font-semibold">
              Migração em processamento
            </h3>
            <p className="mt-2 max-w-md text-sm text-slate-500">
              Os lotes são confirmados individualmente e o checkpoint permite
              retomar com segurança.
            </p>
            <Button className="mt-6" onClick={() => nav("/history")}>
              Acompanhar progresso
            </Button>
          </div>
        </Card>
      )}
      <div className="flex items-center justify-between border-t border-slate-200 pt-5 dark:border-slate-800">
        <Button
          type="button"
          onClick={() => setStep(Math.max(0, step - 1))}
          disabled={step === 0 || step === 4}
          className="bg-white text-slate-700 ring-1 ring-slate-200 hover:bg-slate-50 dark:bg-slate-900 dark:text-white dark:ring-slate-700"
        >
          <ArrowLeft className="size-4" />
          Voltar
        </Button>
        <div className="flex gap-3">
          {step === 2 && (
            <Button onClick={persist} loading={save.isPending}>
              <Save className="size-4" />
              Salvar e simular
            </Button>
          )}
          {step === 3 && simulation?.executable && id && (
            <Button
              onClick={() => execute.mutate(id)}
              loading={execute.isPending}
              className="bg-emerald-500 text-white hover:bg-emerald-400"
            >
              <Play className="size-4" />
              Executar migração
            </Button>
          )}
          {step < 2 && (
            <Button disabled={!canNext} onClick={() => setStep(step + 1)}>
              Continuar
              <ArrowRight className="size-4" />
            </Button>
          )}
        </div>
      </div>
    </div>
  );
  function editTable(index: number, patch: Partial<TableRule>) {
    setTables((current) =>
      current.map((t, i) => (i === index ? { ...t, ...patch } : t)),
    );
  }
  function editColumn(ti: number, ci: number, patch: Partial<ColumnRule>) {
    setTables((current) =>
      current.map((t, i) =>
        i === ti
          ? {
              ...t,
              columns: t.columns.map((c, j) =>
                j === ci ? { ...c, ...patch } : c,
              ),
            }
          : t,
      ),
    );
  }
}
function ConnectionPicker({
  label,
  value,
  setValue,
  items,
  icon,
}: {
  label: string;
  value: string;
  setValue: (v: string) => void;
  items: Connection[];
  icon: React.ReactNode;
}) {
  return (
    <Field label={label}>
      <div className="space-y-2">
        {items.map((c) => (
          <button
            type="button"
            onClick={() => setValue(c.id)}
            key={c.id}
            className={`flex w-full items-center gap-3 rounded-xl border p-4 text-left ${value === c.id ? "border-cyan-400 bg-cyan-50 dark:bg-cyan-500/10" : "border-slate-200 dark:border-slate-700"}`}
          >
            <span className="text-slate-500">{icon}</span>
            <span className="flex-1">
              <span className="block text-sm font-semibold">{c.name}</span>
              <span className="block text-xs text-slate-500">
                {c.engine} · {c.databaseName}
              </span>
            </span>
            {value === c.id && (
              <CheckCircle2 className="size-5 text-cyan-600" />
            )}
          </button>
        ))}
        {!items.length && (
          <p className="rounded-xl border border-dashed border-slate-300 p-5 text-center text-sm text-slate-500">
            Configure uma conexão {label.toLowerCase()} primeiro.
          </p>
        )}
      </div>
    </Field>
  );
}
