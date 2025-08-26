import { RequestHandler } from "express";
import { LoginRequest, LoginResponse, LicenseType, User } from "@shared/types";

// Mock data for demo purposes
const mockLicenseTypes: LicenseType[] = [
  { id: '1', name: 'Asset Management Company', code: 'AMC', isActive: true },
  { id: '2', name: 'Distributor', code: 'Distributor', isActive: true },
  { id: '3', name: 'Transfer Agency', code: 'Transfer Agency', isActive: true },
];

const mockUsers: User[] = [
  {
    id: '1',
    username: 'admin',
    email: 'admin@capvest.com',
    firstName: 'System',
    lastName: 'Administrator',
    licenseType: 'AMC',
    roles: ['admin', 'checker'],
    amcScope: ['ALL'],
    permissions: [
      { module: 'dashboard', actions: ['read'] },
      { module: 'investors', actions: ['read', 'create', 'update', 'delete', 'approve'] },
      { module: 'amc', actions: ['read', 'create', 'update', 'delete', 'approve'] },
      { module: 'transactions', actions: ['read', 'create', 'update', 'delete', 'approve'] },
      { module: 'uploads', actions: ['read', 'create', 'approve'] },
      { module: 'reports', actions: ['read', 'export'] },
    ],
    isActive: true,
    mfaEnabled: false,
  },
  {
    id: '2',
    username: 'maker1',
    email: 'maker@capvest.com',
    firstName: 'John',
    lastName: 'Maker',
    licenseType: 'Distributor',
    roles: ['maker'],
    amcScope: ['HDFC', 'ICICI'],
    permissions: [
      { module: 'dashboard', actions: ['read'] },
      { module: 'investors', actions: ['read', 'create', 'update'] },
      { module: 'transactions', actions: ['read', 'create'] },
    ],
    isActive: true,
    mfaEnabled: true,
  },
];

export const handleLogin: RequestHandler = (req, res) => {
  try {
    const loginRequest: LoginRequest = req.body;
    
    // Find user by username or email
    const user = mockUsers.find(u => 
      u.username === loginRequest.username || 
      u.email === loginRequest.username
    );

    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Invalid credentials'
      });
    }

    if (!user.isActive) {
      return res.status(401).json({
        success: false,
        message: 'Account is inactive. Please contact administrator.'
      });
    }

    if (user.licenseType !== loginRequest.licenseType) {
      return res.status(401).json({
        success: false,
        message: 'Invalid license type for this user'
      });
    }

    // Simple password validation (in real app, use proper hashing)
    if (loginRequest.password !== 'password123') {
      return res.status(401).json({
        success: false,
        message: 'Invalid credentials'
      });
    }

    // MFA validation if enabled
    if (user.mfaEnabled && !loginRequest.mfaCode) {
      return res.json({
        success: true,
        requiresMFA: true,
        message: 'MFA code required'
      });
    }

    if (user.mfaEnabled && loginRequest.mfaCode !== '123456') {
      return res.status(401).json({
        success: false,
        message: 'Invalid MFA code'
      });
    }

    // Generate mock tokens
    const token = `mock_token_${user.id}_${Date.now()}`;
    const refreshToken = `mock_refresh_${user.id}_${Date.now()}`;

    const response: LoginResponse = {
      user,
      token,
      refreshToken,
      requiresMFA: false,
    };

    res.json(response);
  } catch (error) {
    console.error('Login error:', error);
    res.status(500).json({
      success: false,
      message: 'Internal server error'
    });
  }
};

export const handleGetLicenseTypes: RequestHandler = (req, res) => {
  try {
    res.json(mockLicenseTypes);
  } catch (error) {
    console.error('Get license types error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch license types'
    });
  }
};

export const handleRefreshToken: RequestHandler = (req, res) => {
  try {
    const { refreshToken } = req.body;
    
    if (!refreshToken || !refreshToken.startsWith('mock_refresh_')) {
      return res.status(401).json({
        success: false,
        message: 'Invalid refresh token'
      });
    }

    // Extract user ID from token
    const userId = refreshToken.split('_')[2];
    const user = mockUsers.find(u => u.id === userId);
    
    if (!user || !user.isActive) {
      return res.status(401).json({
        success: false,
        message: 'Invalid user or inactive account'
      });
    }

    // Generate new token
    const token = `mock_token_${user.id}_${Date.now()}`;

    res.json({
      success: true,
      token
    });
  } catch (error) {
    console.error('Refresh token error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to refresh token'
    });
  }
};

export const handleValidateMFA: RequestHandler = (req, res) => {
  try {
    const { code } = req.body;
    
    // Simple MFA validation
    const isValid = code === '123456';
    
    res.json({
      success: true,
      valid: isValid
    });
  } catch (error) {
    console.error('MFA validation error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to validate MFA code'
    });
  }
};

export const handleGetCurrentUser: RequestHandler = (req, res) => {
  try {
    // In a real app, extract user from JWT token
    const authHeader = req.headers.authorization;
    
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return res.status(401).json({
        success: false,
        message: 'No valid authorization token provided'
      });
    }

    const token = authHeader.split(' ')[1];
    
    if (!token.startsWith('mock_token_')) {
      return res.status(401).json({
        success: false,
        message: 'Invalid token format'
      });
    }

    // Extract user ID from token
    const userId = token.split('_')[2];
    const user = mockUsers.find(u => u.id === userId);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'User not found'
      });
    }

    res.json({
      success: true,
      data: user
    });
  } catch (error) {
    console.error('Get current user error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to get user information'
    });
  }
};
