import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  CheckCircle2,
  Database,
  Eye,
  LoaderCircle,
  MoreHorizontal,
  Plus,
  Server,
  Trash2,
  X,
} from "lucide-react";
import { toast } from "sonner";
import { api, post } from "../lib/api";
import type { Connection, DatabaseSchema } from "../lib/types";
import {
  Badge,
  Button,
  Card,
  Empty,
  Field,
  Input,
  Select,
} from "../components/ui";
type Form = {
  name: string;
  engine: Connection["engine"];
  purpose: Connection["purpose"];
  host: string;
  port: string;
  databaseName: string;
  username: string;
  password: string;
  sslEnabled: boolean;
};
const initial: Form = {
  name: "",
  engine: "POSTGRESQL",
  purpose: "SOURCE",
  host: "",
  port: "5432",
  databaseName: "",
  username: "",
  password: "",
  sslEnabled: false,
};
export function ConnectionsPage() {
  const qc = useQueryClient();
  const [show, setShow] = useState(false);
  const [inspect, setInspect] = useState<Connection | null>(null);
  const [form, setForm] = useState(initial);
  const { data = [], isLoading } = useQuery({
    queryKey: ["connections"],
    queryFn: () => api<Connection[]>("/api/connections"),
  });
  const create = useMutation({
    mutationFn: () =>
      api<Connection>("/api/connections", {
        method: "POST",
        body: JSON.stringify({
          ...form,
          port: form.engine === "SQLITE" ? null : Number(form.port),
          host: form.engine === "SQLITE" ? null : form.host,
        }),
      }),
    onSuccess: () => {
      toast.success("Conexão salva com segurança");
      setShow(false);
      setForm(initial);
      qc.invalidateQueries({ queryKey: ["connections"] });
    },
    onError: (e) => toast.error(e.message),
  });
  const remove = useMutation({
    mutationFn: (id: string) =>
      api(`/api/connections/${id}`, { method: "DELETE" }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["connections"] }),
  });
  const test = useMutation({
    mutationFn: (id: string) =>
      post<{ success: boolean; message: string; latencyMs: number }>(
        `/api/connections/${id}/test`,
      ),
    onSuccess: (r) =>
      r.success
        ? toast.success(`Conectado em ${r.latencyMs} ms`)
        : toast.error(r.message),
  });
  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <p className="text-sm font-medium text-cyan-700">INFRAESTRUTURA</p>
          <h2 className="mt-1 text-2xl font-semibold tracking-tight">
            Conexões de banco
          </h2>
          <p className="mt-1 text-sm text-slate-500">
            Credenciais criptografadas; origens sempre abertas como somente
            leitura.
          </p>
        </div>
        <Button onClick={() => setShow(true)}>
          <Plus className="size-4" />
          Nova conexão
        </Button>
      </div>
      {isLoading ? (
        <div className="grid place-items-center py-32">
          <LoaderCircle className="animate-spin text-cyan-500" />
        </div>
      ) : !data.length ? (
        <Card>
          <Empty
            icon={<Database />}
            title="Nenhuma conexão configurada"
            text="Adicione uma origem PostgreSQL, MySQL ou SQLite, ou um destino PostgreSQL."
            action={
              <Button onClick={() => setShow(true)}>Adicionar conexão</Button>
            }
          />
        </Card>
      ) : (
        <div className="grid gap-4 lg:grid-cols-2 xl:grid-cols-3">
          {data.map((c) => (
            <Card key={c.id} className="group relative overflow-hidden">
              <div className="absolute inset-x-0 top-0 h-1 bg-gradient-to-r from-cyan-400 to-blue-500 opacity-0 transition group-hover:opacity-100" />
              <div className="flex items-start gap-4">
                <div className="grid size-11 place-items-center rounded-xl bg-slate-100 text-slate-600 dark:bg-slate-800">
                  <Server className="size-5" />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="flex items-center gap-2">
                    <h3 className="truncate font-semibold">{c.name}</h3>
                    <Badge tone={c.purpose === "SOURCE" ? "cyan" : "green"}>
                      {c.purpose === "SOURCE" ? "ORIGEM" : "DESTINO"}
                    </Badge>
                  </div>
                  <p className="mt-1 text-sm text-slate-500">
                    {c.engine} ·{" "}
                    {c.engine === "SQLITE"
                      ? c.databaseName
                      : `${c.host}:${c.port}`}
                  </p>
                </div>
                <MoreHorizontal className="size-4 text-slate-400" />
              </div>
              <div className="mt-5 flex gap-2 border-t border-slate-100 pt-4 dark:border-slate-800">
                <button
                  onClick={() => test.mutate(c.id)}
                  className="flex flex-1 items-center justify-center gap-2 rounded-lg bg-slate-50 px-3 py-2 text-xs font-semibold hover:bg-cyan-50 hover:text-cyan-700 dark:bg-slate-800"
                >
                  <CheckCircle2 className="size-3.5" />
                  Testar
                </button>
                <button
                  onClick={() => setInspect(c)}
                  className="grid size-9 place-items-center rounded-lg bg-slate-50 hover:text-cyan-600 dark:bg-slate-800"
                  aria-label="Inspecionar"
                >
                  <Eye className="size-4" />
                </button>
                <button
                  onClick={() => remove.mutate(c.id)}
                  className="grid size-9 place-items-center rounded-lg bg-slate-50 hover:bg-rose-50 hover:text-rose-600 dark:bg-slate-800"
                  aria-label="Excluir"
                >
                  <Trash2 className="size-4" />
                </button>
              </div>
            </Card>
          ))}
        </div>
      )}
      {show && (
        <div className="fixed inset-0 z-50 grid place-items-center bg-slate-950/60 p-4 backdrop-blur-sm">
          <Card className="max-h-[90vh] w-full max-w-xl overflow-y-auto p-0">
            <div className="sticky top-0 flex items-center justify-between border-b border-slate-200 bg-white px-6 py-5 dark:border-slate-800 dark:bg-slate-900">
              <div>
                <h3 className="text-lg font-semibold">Nova conexão</h3>
                <p className="text-sm text-slate-500">
                  Os segredos nunca retornam pela API.
                </p>
              </div>
              <button onClick={() => setShow(false)}>
                <X />
              </button>
            </div>
            <form
              onSubmit={(e) => {
                e.preventDefault();
                create.mutate();
              }}
              className="grid gap-5 p-6 sm:grid-cols-2"
            >
              <Field label="Nome">
                <Input
                  required
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="ERP legado"
                />
              </Field>
              <Field label="Finalidade">
                <Select
                  value={form.purpose}
                  onChange={(e) =>
                    setForm({
                      ...form,
                      purpose: e.target.value as Form["purpose"],
                    })
                  }
                >
                  <option value="SOURCE">Origem</option>
                  <option value="DESTINATION">Destino</option>
                </Select>
              </Field>
              <Field label="Tecnologia">
                <Select
                  value={form.engine}
                  onChange={(e) => {
                    const engine = e.target.value as Form["engine"];
                    setForm({
                      ...form,
                      engine,
                      port: engine === "MYSQL" ? "3306" : "5432",
                      purpose: engine === "SQLITE" ? "SOURCE" : form.purpose,
                    });
                  }}
                >
                  <option>POSTGRESQL</option>
                  <option>MYSQL</option>
                  <option>SQLITE</option>
                </Select>
              </Field>
              <Field
                label={
                  form.engine === "SQLITE" ? "Arquivo SQLite" : "Banco de dados"
                }
              >
                <Input
                  required
                  value={form.databaseName}
                  onChange={(e) =>
                    setForm({ ...form, databaseName: e.target.value })
                  }
                  placeholder={
                    form.engine === "SQLITE"
                      ? "/demo/source.db"
                      : "nome_do_banco"
                  }
                />
              </Field>
              {form.engine !== "SQLITE" && (
                <>
                  <Field label="Host">
                    <Input
                      required
                      value={form.host}
                      onChange={(e) =>
                        setForm({ ...form, host: e.target.value })
                      }
                      placeholder="source-postgres"
                    />
                  </Field>
                  <Field label="Porta">
                    <Input
                      required
                      type="number"
                      value={form.port}
                      onChange={(e) =>
                        setForm({ ...form, port: e.target.value })
                      }
                    />
                  </Field>
                  <Field label="Usuário">
                    <Input
                      value={form.username}
                      onChange={(e) =>
                        setForm({ ...form, username: e.target.value })
                      }
                    />
                  </Field>
                  <Field label="Senha">
                    <Input
                      type="password"
                      value={form.password}
                      onChange={(e) =>
                        setForm({ ...form, password: e.target.value })
                      }
                    />
                  </Field>
                </>
              )}
              <label className="flex items-center gap-3 text-sm sm:col-span-2">
                <input
                  type="checkbox"
                  checked={form.sslEnabled}
                  onChange={(e) =>
                    setForm({ ...form, sslEnabled: e.target.checked })
                  }
                  className="size-4 accent-cyan-500"
                />
                Exigir SSL/TLS
              </label>
              <div className="flex justify-end gap-3 border-t border-slate-100 pt-5 sm:col-span-2 dark:border-slate-800">
                <Button
                  type="button"
                  onClick={() => setShow(false)}
                  className="bg-slate-100 text-slate-700 hover:bg-slate-200"
                >
                  Cancelar
                </Button>
                <Button loading={create.isPending} type="submit">
                  Salvar conexão
                </Button>
              </div>
            </form>
          </Card>
        </div>
      )}
      {inspect && (
        <SchemaDrawer connection={inspect} close={() => setInspect(null)} />
      )}
    </div>
  );
}
function SchemaDrawer({
  connection,
  close,
}: {
  connection: Connection;
  close: () => void;
}) {
  const { data, isLoading } = useQuery({
    queryKey: ["schema", connection.id],
    queryFn: () =>
      api<DatabaseSchema>(`/api/connections/${connection.id}/schema`),
  });
  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-slate-950/40">
      <aside className="h-full w-full max-w-2xl overflow-y-auto bg-white p-6 shadow-2xl dark:bg-slate-950">
        <div className="mb-6 flex items-start justify-between">
          <div>
            <p className="text-xs font-semibold text-cyan-700">CATÁLOGO</p>
            <h3 className="text-xl font-semibold">{connection.name}</h3>
          </div>
          <button onClick={close}>
            <X />
          </button>
        </div>
        {isLoading ? (
          <LoaderCircle className="animate-spin" />
        ) : (
          <div className="space-y-5">
            {data?.schemas.map((s) => (
              <div key={s.name}>
                <h4 className="mb-2 text-xs font-bold uppercase tracking-wider text-slate-500">
                  {s.name}
                </h4>
                <div className="space-y-2">
                  {s.tables.map((t) => (
                    <details
                      key={t.name}
                      className="rounded-xl border border-slate-200 p-4 dark:border-slate-800"
                    >
                      <summary className="cursor-pointer font-medium">
                        {t.name}{" "}
                        <span className="ml-2 text-xs font-normal text-slate-400">
                          {t.estimatedRows} registros
                        </span>
                      </summary>
                      <div className="mt-3 divide-y divide-slate-100 text-sm dark:divide-slate-800">
                        {t.columns.map((c) => (
                          <div
                            key={c.name}
                            className="flex justify-between py-2"
                          >
                            <span>
                              {c.name}
                              {t.primaryKey.includes(c.name) && (
                                <span className="ml-2 text-[10px] text-amber-500">
                                  PK
                                </span>
                              )}
                            </span>
                            <span className="text-slate-500">
                              {c.databaseType}
                              {c.nullable ? " · null" : ""}
                            </span>
                          </div>
                        ))}
                      </div>
                    </details>
                  ))}
                </div>
              </div>
            ))}
          </div>
        )}
      </aside>
    </div>
  );
}
