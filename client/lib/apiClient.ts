// Base URL for API requests
const API_BASE_URL = 'http://localhost:3001';

// Interfaces for API responses
interface JwtResponse {
  access_token: string;
  refresh_token: string;
  token_type: string;
  user_id: number;
  username: string;
  email: string;
  roles: string[];
}

interface LicenseType {
  id: string;
  name: string;
  code: string;
  isActive: boolean;
}

// Helper function to handle responses
const handleResponse = async <T>(response: Response): Promise<T> => {
  console.log(`API Response [${response.status} ${response.statusText}]:`, response);
  
  // Handle 204 No Content
  if (response.status === 204) {
    return {} as T;
  }
  
  try {
    const data = await response.json().catch(() => ({}));
    
    if (!response.ok) {
      console.error('API Error Response:', {
        status: response.status,
        statusText: response.statusText,
        data
      });
      
      const error = new Error(
        data.message || 
        data.error?.message || 
        `Request failed with status ${response.status}: ${response.statusText}`
      ) as Error & { response?: Response; data?: any };
      
      error.response = response;
      error.data = data;
      throw error;
    }
    
    return data as T;
  } catch (error) {
    console.error('Error handling response:', error);
    throw error;
  }
};

// Generic request function
export const apiRequest = async <T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> => {
  const url = endpoint.startsWith('http') ? endpoint : `${API_BASE_URL}${endpoint}`;
  
  // Add default headers
  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  // Add auth token if available
  const token = localStorage.getItem('capvest_access_token');
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  console.log('API Request:', {
    url,
    method: options.method || 'GET',
    headers,
    body: options.body ? JSON.parse(options.body as string) : undefined,
  });

  try {
    const response = await fetch(url, {
      ...options,
      headers,
    });

    return await handleResponse(response);
  } catch (error) {
    console.error('API Request Failed:', {
      url,
      error: error instanceof Error ? error.message : 'Unknown error',
    });
    throw error;
  }
};

// Auth API
export const authApi = {
  /**
   * Authenticate user and get JWT tokens
   */
  login: async (credentials: { username: string; password: string }) => {
    return apiRequest<JwtResponse>('/api/auth/signin', {
      method: 'POST',
      body: JSON.stringify(credentials),
    });
  },
  
  /**
   * Validate JWT token
   */
  validateToken: async (token: string): Promise<boolean> => {
    try {
      await apiRequest<{ valid: boolean }>('/api/auth/validate', {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      return true;
    } catch (error) {
      return false;
    }
  },
  
  /**
   * Refresh access token using refresh token
   */
  refreshToken: async (data: { refreshToken: string }) => {
    return apiRequest<JwtResponse>('/api/auth/refresh-token', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
  
  /**
   * Logout user and invalidate refresh token
   */
  logout: async (token: string) => {
    return apiRequest('/api/auth/logout', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
  },
  
  /**
   * Get available license types
   */
  getLicenseTypes: async () => {
    return apiRequest<LicenseType[]>('/api/auth/license-types');
  },
  
  /**
   * Register a new user
   */
  signup: async (data: { 
    username: string; 
    email: string; 
    fullName: string; 
    password: string;
    roles?: string[];
  }) => {
    return apiRequest<{ message: string }>('/api/auth/signup', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
};

// Dashboard API
export const dashboardApi = {
  getKPIs: () => 
    apiRequest<any>('/api/dashboard/kpis'),

  getApprovals: (query: any) => {
    const params = new URLSearchParams();
    if (query.page) params.append('page', query.page.toString());
    if (query.limit) params.append('limit', query.limit.toString());
    if (query.search) params.append('search', query.search);
    
    return apiRequest<any>(`/api/dashboard/approvals?${params.toString()}`);
  },
};

// Masters API
export const mastersApi = {
  getInvestors: (query: any) => {
    const params = new URLSearchParams();
    if (query.page) params.append('page', query.page.toString());
    if (query.limit) params.append('limit', query.limit.toString());
    if (query.search) params.append('search', query.search);
    if (query.status) params.append('status', query.status);
    
    return apiRequest<any>(`/api/masters/investors?${params.toString()}`);
  },

  approveInvestor: (id: string) => 
    apiRequest(`/api/masters/investors/${id}/approve`, {
      method: 'POST',
    }),

  rejectInvestor: (id: string, reason: string) => 
    apiRequest(`/api/masters/investors/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ reason }),
    }),
};

// Notifications API
export const notificationsApi = {
  getNotifications: () => 
    apiRequest<any[]>('/api/notifications'),

  markAsRead: (id: string) => 
    apiRequest(`/api/notifications/${id}/read`, {
      method: 'POST',
    }),

  markAllAsRead: () => 
    apiRequest('/api/notifications/read-all', {
      method: 'POST',
    }),
};

export default {
  auth: authApi,
  dashboard: dashboardApi,
  masters: mastersApi,
  notifications: notificationsApi,
};
