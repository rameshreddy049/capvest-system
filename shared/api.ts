// CapVest Mutual Fund Core System - API Interfaces

import { 
  User, 
  LoginRequest, 
  LoginResponse, 
  LicenseType, 
  MenuItem, 
  KPICard, 
  ApprovalItem,
  Investor,
  AMC,
  Transaction,
  FileUpload,
  FormSchema,
  TableQuery,
  TableResponse,
  ApiResponse,
  LOV,
  Report,
  Notification,
  ColumnMapping
} from './types';

// Auth APIs
export interface AuthAPI {
  login: (request: LoginRequest) => Promise<LoginResponse>;
  logout: () => Promise<void>;
  refreshToken: () => Promise<{ token: string }>;
  validateMFA: (code: string) => Promise<{ valid: boolean }>;
  getLicenseTypes: () => Promise<LicenseType[]>;
}

// User APIs
export interface UserAPI {
  getCurrentUser: () => Promise<User>;
  updateProfile: (data: Partial<User>) => Promise<User>;
  changePassword: (oldPassword: string, newPassword: string) => Promise<void>;
}

// Navigation APIs
export interface NavigationAPI {
  getMenuItems: () => Promise<MenuItem[]>;
  getPermissions: () => Promise<string[]>;
}

// Dashboard APIs
export interface DashboardAPI {
  getKPICards: () => Promise<KPICard[]>;
  getApprovals: (query?: TableQuery) => Promise<TableResponse<ApprovalItem>>;
  getNotifications: (unreadOnly?: boolean) => Promise<Notification[]>;
}

// Investor APIs
export interface InvestorAPI {
  getInvestors: (query?: TableQuery) => Promise<TableResponse<Investor>>;
  getInvestor: (id: string) => Promise<Investor>;
  createInvestor: (data: Omit<Investor, 'id' | 'createdAt' | 'updatedAt' | 'makerChecker'>) => Promise<Investor>;
  updateInvestor: (id: string, data: Partial<Investor>) => Promise<Investor>;
  deleteInvestor: (id: string) => Promise<void>;
  approveInvestor: (id: string, reason?: string) => Promise<Investor>;
  rejectInvestor: (id: string, reason: string) => Promise<Investor>;
}

// AMC APIs
export interface AMCAPI {
  getAMCs: (query?: TableQuery) => Promise<TableResponse<AMC>>;
  getAMC: (id: string) => Promise<AMC>;
  createAMC: (data: Omit<AMC, 'id' | 'createdAt' | 'updatedAt' | 'makerChecker'>) => Promise<AMC>;
  updateAMC: (id: string, data: Partial<AMC>) => Promise<AMC>;
  deleteAMC: (id: string) => Promise<void>;
  approveAMC: (id: string, reason?: string) => Promise<AMC>;
  rejectAMC: (id: string, reason: string) => Promise<AMC>;
}

// Transaction APIs
export interface TransactionAPI {
  getTransactions: (query?: TableQuery) => Promise<TableResponse<Transaction>>;
  getTransaction: (id: string) => Promise<Transaction>;
  createTransaction: (data: Omit<Transaction, 'id' | 'createdAt' | 'makerChecker'>) => Promise<Transaction>;
  updateTransaction: (id: string, data: Partial<Transaction>) => Promise<Transaction>;
  deleteTransaction: (id: string) => Promise<void>;
  approveTransaction: (id: string, reason?: string) => Promise<Transaction>;
  rejectTransaction: (id: string, reason: string) => Promise<Transaction>;
  processTransactions: (ids: string[]) => Promise<void>;
}

// File Upload APIs
export interface FileUploadAPI {
  uploadFile: (file: File, type: string) => Promise<FileUpload>;
  getUploadStatus: (id: string) => Promise<FileUpload>;
  getUploads: (query?: TableQuery) => Promise<TableResponse<FileUpload>>;
  downloadTemplate: (type: string) => Promise<Blob>;
  downloadErrors: (uploadId: string) => Promise<Blob>;
  validateFile: (uploadId: string, columnMappings: ColumnMapping[]) => Promise<FileUpload>;
  processFile: (uploadId: string) => Promise<FileUpload>;
  approveUpload: (id: string, reason?: string) => Promise<FileUpload>;
  rejectUpload: (id: string, reason: string) => Promise<FileUpload>;
}

// Form APIs
export interface FormAPI {
  getFormSchema: (formId: string) => Promise<FormSchema>;
  getFormData: (formId: string, recordId?: string) => Promise<any>;
  saveFormData: (formId: string, data: any, recordId?: string) => Promise<any>;
  validateFormData: (formId: string, data: any) => Promise<{ valid: boolean; errors?: any }>;
}

// LOV (List of Values) APIs
export interface LOVAPI {
  getAMCs: () => Promise<LOV[]>;
  getSchemes: (amcId?: string) => Promise<LOV[]>;
  getInvestors: (amcId?: string) => Promise<LOV[]>;
  getDistributors: () => Promise<LOV[]>;
  getLOV: (type: string, filters?: any) => Promise<LOV[]>;
}

// Report APIs
export interface ReportAPI {
  getReports: () => Promise<Report[]>;
  getReport: (id: string) => Promise<Report>;
  generateReport: (id: string, parameters?: any) => Promise<any>;
  exportReport: (id: string, format: 'pdf' | 'excel' | 'csv', parameters?: any) => Promise<Blob>;
}

// Maker-Checker APIs
export interface MakerCheckerAPI {
  getPendingApprovals: (query?: TableQuery) => Promise<TableResponse<ApprovalItem>>;
  approve: (type: string, id: string, reason?: string) => Promise<void>;
  reject: (type: string, id: string, reason: string) => Promise<void>;
  reverse: (type: string, id: string, reason: string) => Promise<void>;
}

// Legacy demo interface for compatibility
export interface DemoResponse {
  message: string;
}

// Main API interface combining all modules
export interface CapVestAPI {
  auth: AuthAPI;
  user: UserAPI;
  navigation: NavigationAPI;
  dashboard: DashboardAPI;
  investor: InvestorAPI;
  amc: AMCAPI;
  transaction: TransactionAPI;
  fileUpload: FileUploadAPI;
  form: FormAPI;
  lov: LOVAPI;
  report: ReportAPI;
  makerChecker: MakerCheckerAPI;
}
