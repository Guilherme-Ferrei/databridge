export type User = { id: string; name: string; email: string; role: string };
export type Connection = {
  id: string;
  name: string;
  engine: "POSTGRESQL" | "MYSQL" | "SQLITE";
  purpose: "SOURCE" | "DESTINATION";
  host?: string;
  port?: number;
  databaseName: string;
  sslEnabled: boolean;
  createdAt: string;
  updatedAt: string;
};
export type ColumnInfo = {
  name: string;
  databaseType: string;
  jdbcType: number;
  size?: number;
  scale?: number;
  nullable: boolean;
  defaultValue?: string;
  ordinal: number;
};
export type TableInfo = {
  schema: string;
  name: string;
  type: string;
  estimatedRows: number;
  columns: ColumnInfo[];
  primaryKey: string[];
  foreignKeys: unknown[];
  indexes: unknown[];
};
export type DatabaseSchema = {
  schemas: { name: string; tables: TableInfo[] }[];
};
export type ColumnRule = {
  sourceColumn: string;
  destinationColumn: string;
  destinationType: string;
  nullable: boolean;
  defaultValue: string | null;
  transforms: { type: string; argument?: string; secondaryArgument?: string }[];
  ignored: boolean;
};
export type TableRule = {
  sourceSchema: string;
  sourceTable: string;
  destinationSchema: string;
  destinationTable: string;
  createDestination: boolean;
  conflictColumns: string[];
  columns: ColumnRule[];
};
export type Plan = {
  id: string;
  name: string;
  sourceId: string;
  destinationId: string;
  duplicatePolicy: string;
  batchSize: number;
  mapping: { tables: TableRule[] };
  createdAt: string;
  updatedAt: string;
};
export type Run = {
  id: string;
  planId: string;
  planName: string;
  status: string;
  processedRecords: number;
  rejectedRecords: number;
  totalRecords: number;
  checkpointOffset: number;
  checkpointTable: number;
  startedAt?: string;
  finishedAt?: string;
  errorSummary?: string;
  validation?: unknown;
};
export type Dashboard = {
  plans: number;
  completed: number;
  failed: number;
  processed: number;
  rejected: number;
  recentRuns: Run[];
};
