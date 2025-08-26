// CapVest Mutual Fund Core System - Shared Types

export enum ERole {
  ROLE_SYS_ADMIN = 'ROLE_SYS_ADMIN',
  ROLE_MAKER = 'ROLE_MAKER',
  ROLE_CHECKER = 'ROLE_CHECKER',
  ROLE_VIEWER = 'ROLE_VIEWER'
}

export interface User {
  id: string;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  licenseType: 'AMC' | 'Distributor' | 'Transfer Agency';
  roles: ERole[];
  amcScope: string[];
  permissions: Permission[];
  isActive: boolean;
  lastLogin?: Date;
  mfaEnabled: boolean;
  passwordExpired?: boolean;
}

export interface Permission {
  module: string;
  actions: string[];
  scopes?: string[];
}

export interface LoginRequest {
  username: string;
  password: string;
  licenseType: 'AMC' | 'Distributor' | 'Transfer Agency';
  mfaCode?: string;
}

export interface LoginResponse {
  user: User;
  token: string;
  refreshToken: string;
  requiresMFA: boolean;
  message?: string;
  roles: ERole[];
  expiresIn: number;
}

export interface LicenseType {
  id: string;
  name: string;
  code: 'AMC' | 'Distributor' | 'Transfer Agency';
  isActive: boolean;
}

export interface MenuItem {
  id: string;
  label: string;
  icon?: string;
  path?: string;
  children?: MenuItem[];
  permissions?: string[];
  licenseTypes?: string[];
  amcScopes?: string[];
}

export interface KPICard {
  id: string;
  title: string;
  value: string | number;
  trend?: 'up' | 'down' | 'neutral';
  trendValue?: string;
  icon?: string;
  color?: string;
}

export interface ApprovalItem {
  id: string;
  entity: string;
  action: string;
  status: 'pending' | 'approved' | 'rejected';
  maker: string;
  checker?: string;
  createdAt: Date;
  updatedAt?: Date;
  data?: any;
  reason?: string;
}

export type MakerCheckerStatus = 'draft' | 'pending' | 'approved' | 'rejected' | 'deleted' | 'reversed';

export interface MakerCheckerRecord {
  id: string;
  status: MakerCheckerStatus;
  makerId: string;
  makerName: string;
  checkerId?: string;
  checkerName?: string;
  createdAt: Date;
  updatedAt?: Date;
  reason?: string;
  data: any;
}

export interface Investor {
  id: string;
  name: string;
  email: string;
  mobile: string;
  amcId: string;
  amcName?: string;
  kycStatus: 'pending' | 'completed' | 'rejected';
  isActive: boolean;
  createdAt: Date;
  updatedAt: Date;
  makerChecker: MakerCheckerRecord;
}

export interface AMC {
  id: string;
  name: string;
  code: string;
  status: 'active' | 'inactive';
  registrationNumber?: string;
  contactEmail?: string;
  contactPhone?: string;
  address?: string;
  createdAt: Date;
  updatedAt: Date;
  makerChecker: MakerCheckerRecord;
}

export interface Transaction {
  id: string;
  type: 'purchase' | 'redemption' | 'sip' | 'stp';
  investorId: string;
  investorName?: string;
  schemeId: string;
  schemeName?: string;
  amcId: string;
  amcName?: string;
  amount: number;
  units?: number;
  nav?: number;
  status: 'pending' | 'processed' | 'failed' | 'cancelled';
  transactionDate: Date;
  processedDate?: Date;
  createdAt: Date;
  makerChecker: MakerCheckerRecord;
}

export interface FileUpload {
  id: string;
  fileName: string;
  fileType: 'csv' | 'xlsx' | 'json';
  totalRows: number;
  processedRows: number;
  successRows: number;
  failedRows: number;
  status: 'uploading' | 'validating' | 'processing' | 'completed' | 'failed';
  uploadedBy: string;
  uploadedAt: Date;
  processedAt?: Date;
  errors?: FileUploadError[];
  makerChecker: MakerCheckerRecord;
}

export interface FileUploadError {
  row: number;
  field: string;
  value: string;
  error: string;
}

export interface ColumnMapping {
  fileColumn: string;
  systemField: string;
  isRequired: boolean;
  dataType: 'string' | 'number' | 'date' | 'boolean';
  validation?: string;
}

export interface FormField {
  id: string;
  name: string;
  label: string;
  type: 'text' | 'email' | 'select' | 'multiselect' | 'date' | 'number' | 'textarea' | 'checkbox';
  required: boolean;
  validation?: any;
  options?: { value: string; label: string }[];
  placeholder?: string;
  helpText?: string;
  dependsOn?: string;
  permissions?: string[];
}

export interface FormSchema {
  id: string;
  name: string;
  title: string;
  fields: FormField[];
  permissions?: string[];
  licenseTypes?: string[];
  amcScopes?: string[];
}

export interface TableColumn {
  id: string;
  key: string;
  label: string;
  type: 'text' | 'number' | 'date' | 'badge' | 'actions';
  sortable?: boolean;
  filterable?: boolean;
  width?: string;
  align?: 'left' | 'center' | 'right';
}

export interface TableFilter {
  key: string;
  value: any;
  operator: 'eq' | 'ne' | 'gt' | 'lt' | 'gte' | 'lte' | 'like' | 'in';
}

export interface TableSort {
  key: string;
  direction: 'asc' | 'desc';
}

export interface TableQuery {
  page: number;
  limit: number;
  search?: string;
  filters?: TableFilter[];
  sort?: TableSort;
}

export interface TableResponse<T> {
  data: T[];
  total: number;
  page: number;
  limit: number;
  totalPages: number;
}

export interface ApiResponse<T = any> {
  success: boolean;
  data?: T;
  message?: string;
  errors?: string[];
}

export interface LOV {
  value: string;
  label: string;
  metadata?: any;
}

export interface Report {
  id: string;
  name: string;
  title: string;
  description?: string;
  type: 'table' | 'chart' | 'dashboard';
  parameters?: FormField[];
  permissions?: string[];
  licenseTypes?: string[];
  amcScopes?: string[];
}

export interface Notification {
  id: string;
  title: string;
  message: string;
  type: 'info' | 'success' | 'warning' | 'error';
  userId?: string;
  isRead: boolean;
  createdAt: Date;
  metadata?: any;
}
