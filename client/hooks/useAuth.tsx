import React, { createContext, useContext, useState, useEffect, ReactNode, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { User, LoginRequest, LoginResponse, LicenseType } from '@shared/types';
import { authApi } from '../lib/apiClient';

// Token refresh interval (5 minutes before expiration)
const TOKEN_REFRESH_INTERVAL = 4 * 60 * 1000; // 4 minutes

interface AuthContextType {
  user: User | null;
  token: string | null;
  refreshToken: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (credentials: LoginRequest) => Promise<LoginResponse>;
  logout: () => void;
  refreshAuthToken: () => Promise<string | null>;
  licenseTypes: LicenseType[];
  error: string | null;
  navigate?: (to: string) => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const navigate = useNavigate();
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [refreshToken, setRefreshToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // Initialize with default license types to prevent undefined errors
  const [licenseTypes, setLicenseTypes] = useState<LicenseType[]>([
    { id: '1', name: 'Asset Management Company', code: 'AMC', isActive: true },
    { id: '2', name: 'Distributor', code: 'Distributor', isActive: true },
    { id: '3', name: 'Transfer Agency', code: 'Transfer Agency', isActive: true },
  ]);
  
  // Token refresh timer
  const [refreshTimer, setRefreshTimer] = useState<NodeJS.Timeout | null>(null);

  // Validate and refresh token
  const validateAndRefreshToken = useCallback(async (): Promise<boolean> => {
    const currentToken = token || localStorage.getItem('capvest_access_token');
    const currentRefreshToken = refreshToken || localStorage.getItem('capvest_refresh_token');
    
    if (!currentToken || !currentRefreshToken) return false;
    
    try {
      // Check if token is still valid
      const isValid = await authApi.validateToken(currentToken);
      
      if (!isValid) {
        // Try to refresh the token using the refreshAuthToken function
        const newToken = await refreshAuthToken();
        
        if (newToken) {
          // Set up refresh timer with the new token
          setupTokenRefresh(newToken);
          return true;
        }
        return false;
      }
      
      // Set up refresh timer if token is still valid
      setupTokenRefresh(currentToken);
      return true;
    } catch (error) {
      console.error('Token validation/refresh failed:', error);
      return false;
    }
  }, [token, refreshToken]);

  // Load initial auth state from storage
  useEffect(() => {
    const loadAuthState = async () => {
      try {
        const savedToken = localStorage.getItem('capvest_access_token');
        const savedRefreshToken = localStorage.getItem('capvest_refresh_token');
        const savedUser = localStorage.getItem('capvest_user');
        
        if (savedToken && savedRefreshToken && savedUser) {
          const parsedUser = JSON.parse(savedUser);
          if (parsedUser && typeof parsedUser === 'object') {
            setToken(savedToken);
            setRefreshToken(savedRefreshToken);
            setUser(parsedUser);
            
            // Validate token and set up refresh timer
            await validateAndRefreshToken();
          }
        }
      } catch (error) {
        console.error('Error loading auth state:', error);
        logout();
      } finally {
        setIsLoading(false);
      }
    };
    
    loadAuthState();
    
    // Clean up refresh timer on unmount
    return () => {
      if (refreshTimer) {
        clearTimeout(refreshTimer);
      }
    };
  }, [validateAndRefreshToken]);
  
  // Set up token refresh timer
  const setupTokenRefresh = (token: string) => {
    // Clear existing timer
    if (refreshTimer) {
      clearTimeout(refreshTimer);
    }
    
    // Set new timer to refresh token before it expires
    const timer = setTimeout(() => {
      validateAndRefreshToken();
    }, TOKEN_REFRESH_INTERVAL);
    
    setRefreshTimer(timer);
  };

  // Load license types on component mount
  useEffect(() => {
    const loadLicenseTypes = async () => {
      try {
        const data = await authApi.getLicenseTypes();
        // Ensure we always have an array
        if (Array.isArray(data)) {
          setLicenseTypes(data);
        }
      } catch (error) {
        console.error('Error loading license types:', error);
        // Keep default license types on error
      } finally {
        setIsLoading(false);
      }
    };
    
    loadLicenseTypes();
  }, []);

  // Login function to handle user authentication
  const login = async (credentials: LoginRequest): Promise<LoginResponse> => {
    console.log('Starting login process...');
    setIsLoading(true);
    try {
      // Validate required fields
      console.log('Validating credentials...', {
        username: !!credentials.username,
        password: '***',
        licenseType: credentials.licenseType
      });
      
      if (!credentials.username || !credentials.password || !credentials.licenseType) {
        const error = new Error('Username, password, and license type are required');
        console.error('Validation error:', error);
        throw error;
      }

      // Call the API client
      console.log('Calling authApi.login...');
      const response = await authApi.login({
        username: credentials.username.trim(),
        password: credentials.password,
        licenseType: credentials.licenseType
      });
      
      console.log('Login response received:', response);
      
      // The response from authApi.login is the data we need
      const { user, token, refreshToken } = response;
      
      if (!token || !refreshToken) {
        throw new Error('Invalid response from server: Missing tokens');
      }
      
      console.log('Storing tokens and user data...');
      // Save token and user data to local storage
      localStorage.setItem('capvest_access_token', token);
      localStorage.setItem('capvest_refresh_token', refreshToken);
      localStorage.setItem('capvest_user', JSON.stringify(user));
      
      // Update state
      setToken(token);
      setRefreshToken(refreshToken);
      setUser(user);
      
      console.log('Tokens and user data stored successfully');
      
      // Set up token refresh
      setupTokenRefresh(token);
      
      return response;
      
    } catch (error) {
      console.error('Login error:', error);
      const errorMessage = error instanceof Error ? error.message : 'Login failed. Please try again.';
      throw new Error(errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  // Logout function to handle user logout
  const logout = () => {
    // Clear all auth-related data from localStorage
    localStorage.removeItem('capvest_token');
    localStorage.removeItem('capvest_refresh_token');
    localStorage.removeItem('capvest_user');
    
    // Reset all state
    setUser(null);
    setToken(null);
    setRefreshToken(null);
    
    // Clear any existing refresh timer
    if (refreshTimer) {
      clearTimeout(refreshTimer);
      setRefreshTimer(null);
    }
    
    // Redirect to login page if navigation is available
    if (navigateRef.current) {
      navigateRef.current('/login');
    } else {
      // Fallback to window.location if navigate is not available
      window.location.href = '/login';
    }
  };

  // Function to refresh the authentication token
  const refreshAuthToken = async () => {
    const currentRefreshToken = localStorage.getItem('capvest_refresh_token');
    if (!currentRefreshToken) {
      throw new Error('No refresh token available');
    }

    try {
      const data = await authApi.refreshToken({ refreshToken: currentRefreshToken });
      
      // Update stored tokens
      localStorage.setItem('capvest_access_token', data.access_token);
      if (data.refresh_token) {
        localStorage.setItem('capvest_refresh_token', data.refresh_token);
      }
      
      // Update tokens in state
      setToken(data.access_token);
      if (data.refresh_token) {
        setRefreshToken(data.refresh_token);
      }
      
      return data.access_token;
    } catch (error) {
      console.error('Error refreshing token:', error);
      // Logout on refresh token failure
      logout();
      throw error;
    }
  };

  const value = {
    user,
    token,
    refreshToken,
    isAuthenticated: !!user && !!token,
    isLoading,
    login,
    logout,
    refreshAuthToken,
    licenseTypes,
    error,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};
