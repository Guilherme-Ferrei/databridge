import { KeyRound, Network, ShieldCheck, UserRound } from "lucide-react";
import { useAuth } from "../auth";
import { Badge, Card } from "../components/ui";
export function SettingsPage() {
  const { user } = useAuth();
  return (
    <div className="space-y-6">
      <div>
        <p className="text-sm font-medium text-cyan-700">WORKSPACE</p>
        <h2 className="mt-1 text-2xl font-semibold">Configurações</h2>
      </div>
      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-indigo-50 p-3 text-indigo-600 dark:bg-indigo-500/10">
              <UserRound />
            </div>
            <div>
              <h3 className="font-semibold">Perfil</h3>
              <p className="text-sm text-slate-500">
                Identidade e nível de acesso
              </p>
            </div>
          </div>
          <dl className="mt-6 space-y-4 text-sm">
            <div className="flex justify-between border-b border-slate-100 pb-3 dark:border-slate-800">
              <dt className="text-slate-500">Nome</dt>
              <dd className="font-medium">{user?.name}</dd>
            </div>
            <div className="flex justify-between border-b border-slate-100 pb-3 dark:border-slate-800">
              <dt className="text-slate-500">E-mail</dt>
              <dd className="font-medium">{user?.email}</dd>
            </div>
            <div className="flex justify-between">
              <dt className="text-slate-500">Perfil</dt>
              <dd>
                <Badge tone="cyan">{user?.role}</Badge>
              </dd>
            </div>
          </dl>
        </Card>
        <Card>
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-emerald-50 p-3 text-emerald-600 dark:bg-emerald-500/10">
              <ShieldCheck />
            </div>
            <div>
              <h3 className="font-semibold">Postura de segurança</h3>
              <p className="text-sm text-slate-500">
                Controles ativos neste ambiente
              </p>
            </div>
          </div>
          <div className="mt-6 space-y-3">
            {[
              [
                KeyRound,
                "Credenciais AES-256-GCM",
                "Segredos não são retornados pela API",
              ],
              [
                Network,
                "Proteção de rede",
                "Hosts locais dependem de permissão explícita",
              ],
              [
                ShieldCheck,
                "Auditoria",
                "Operações críticas geram eventos imutáveis",
              ],
            ].map(([Icon, title, text]) => (
              <div
                className="flex gap-3 rounded-xl bg-slate-50 p-3 dark:bg-slate-800/60"
                key={title as string}
              >
                {typeof Icon !== "string" && (
                  <Icon className="mt-0.5 size-4 text-emerald-500" />
                )}
                <div>
                  <p className="text-sm font-medium">{title as string}</p>
                  <p className="text-xs text-slate-500">{text as string}</p>
                </div>
              </div>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
