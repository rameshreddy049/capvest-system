import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { Loader2, Shield, AlertCircle, Eye, EyeOff } from 'lucide-react';
import { cn } from '@/lib/utils';
import { authApi } from '@/lib/apiClient';

interface LoginFormData {
  username: string;
  password: string;
  licenseType: 'AMC' | 'Distributor' | 'Transfer Agency' | '';
  mfaCode?: string;
}

interface FormErrors {
  username?: string;
  password?: string;
  licenseType?: string;
  mfaCode?: string;
  general?: string;
}

export default function Login() {
  const navigate = useNavigate();
  const { login, licenseTypes = [], isLoading: authLoading } = useAuth();
  // Ensure licenseTypes is always an array
  const safeLicenseTypes = Array.isArray(licenseTypes) ? licenseTypes : [];
  
  const [formData, setFormData] = useState<LoginFormData>({
    username: '',
    password: '',
    licenseType: '',
    mfaCode: '',
  });
  
  const [errors, setErrors] = useState<FormErrors>({});
  const [isLoading, setIsLoading] = useState(false);
  const [showMFA, setShowMFA] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [loginAttempts, setLoginAttempts] = useState(0);

  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};

    if (!formData.username.trim()) {
      newErrors.username = 'Username/Email is required';
    } else if (formData.username.includes('@') && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.username)) {
      newErrors.username = 'Please enter a valid email address';
    }

    if (!formData.password) {
      newErrors.password = 'Password is required';
    } else if (formData.password.length < 6) {
      newErrors.password = 'Password must be at least 6 characters';
    }

    if (!formData.licenseType) {
      newErrors.licenseType = 'License Type is required';
    }

    if (showMFA && (!formData.mfaCode || formData.mfaCode.length !== 6)) {
      newErrors.mfaCode = 'Please enter a valid 6-digit MFA code';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleInputChange = (field: keyof LoginFormData, value: string) => {
    // Ensure licenseType is always a string
    const newValue = field === 'licenseType' ? String(value) : value;
    
    setFormData(prev => ({
      ...prev,
      [field]: newValue
    }));
    
    // Clear field-specific error when user starts typing
    if (errors[field]) {
      setErrors(prev => ({ ...prev, [field]: undefined }));
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      console.log('Form validation failed');
      return;
    }
    
    setIsLoading(true);
    setErrors({});
    
    try {
      // Call the login API
      const response = await authApi.login({
        username: formData.username,
        password: formData.password,
      });
      
      // The auth context will handle storing tokens and redirecting
      // If we need to handle MFA in the future, we can add it here
      
    } catch (error: any) {
      console.error('Login error:', error);
      
      // Handle specific error cases
      let errorMessage = 'Login failed. Please check your credentials and try again.';
      
      if (error.response) {
        // Handle HTTP errors
        switch (error.response.status) {
          case 401:
            errorMessage = 'Invalid username or password';
            break;
          case 403:
            errorMessage = 'Account is locked. Please contact support.';
            break;
          case 429:
            errorMessage = 'Too many login attempts. Please try again later.';
            break;
          default:
            errorMessage = error.response.data?.message || errorMessage;
            console.error({
              message: errorMessage,
              response: error.response,
              // @ts-ignore
              status: error.status
            });
            break;
        }
        
        if (error.message.includes('MFA')) {
          errorMessage = 'Invalid MFA code. Please try again.';
          setShowMFA(true);
        } else if (error.message.includes('account locked')) {
          errorMessage = 'Your account has been locked due to multiple failed attempts.';
        } else if (error.message) {
          errorMessage = error.message;
        }
      } else {
        console.error('Unknown error type:', typeof error, error);
      }
      
      console.log('Setting error message:', errorMessage);
      setErrors({ general: errorMessage });
      setLoginAttempts(prev => prev + 1);
    } finally {
      console.log('Login attempt completed');
      setIsLoading(false);
    }
  };

  if (authLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-capvest-blue-light to-white">
        <div className="flex items-center gap-2">
          <Loader2 className="h-6 w-6 animate-spin text-capvest-blue" />
          <span className="text-capvest-gray">Loading...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-capvest-blue-light to-white px-4">
      <Card className="w-full max-w-md shadow-xl border-0">
        <CardHeader className="text-center pb-6">
          <div className="mx-auto mb-4 w-16 h-16 bg-capvest-blue rounded-full flex items-center justify-center">
            <Shield className="h-8 w-8 text-white" />
          </div>
          <CardTitle className="text-2xl font-bold text-capvest-blue">CapVest</CardTitle>
          <CardDescription className="text-capvest-gray">
            Mutual Fund Core System
            {showMFA && (
              <div className="mt-2 text-sm font-medium text-capvest-blue">
                Multi-Factor Authentication Required
              </div>
            )}
          </CardDescription>
        </CardHeader>
        
        <CardContent>
          <div className="flex flex-col space-y-6">
            <div className="text-center">
              <h1 className="text-2xl font-bold text-capvest-blue">Welcome Back</h1>
              <p className="text-sm text-muted-foreground">Sign in to your account to continue</p>
            </div>
            
            {errors.general && (
              <Alert variant="destructive" className="mt-2">
                <AlertCircle className="h-4 w-4" />
                <AlertDescription className="ml-2">{errors.general}</AlertDescription>
              </Alert>
            )}

            {loginAttempts >= 3 && !showMFA && (
              <Alert variant="destructive">
                <AlertCircle className="h-4 w-4" />
                <AlertDescription>
                  Multiple failed attempts detected. Your account may be locked temporarily.
                </AlertDescription>
              </Alert>
            )}

            {!showMFA && (
              <>
                <div className="space-y-2">
                  <Label htmlFor="username">Username/Email</Label>
                  <Input
                    id="username"
                    type="text"
                    placeholder="Enter username or email"
                    value={formData.username}
                    onChange={(e) => handleInputChange('username', e.target.value)}
                    className={cn(errors.username && 'border-red-500')}
                    disabled={isLoading}
                    autoComplete="username"
                    autoFocus
                  />
                  {errors.username && (
                    <p className="text-sm text-red-500">{errors.username}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="password">Password</Label>
                  <div className="relative">
                    <Input
                      id="password"
                      type={showPassword ? 'text' : 'password'}
                      placeholder="Enter password"
                      value={formData.password}
                      onChange={(e) => handleInputChange('password', e.target.value)}
                      className={cn(errors.password && 'border-red-500', 'pr-10')}
                      disabled={isLoading}
                      autoComplete="current-password"
                    />
                    <Button
                      type="button"
                      variant="ghost"
                      size="sm"
                      className="absolute right-0 top-0 h-full px-3 py-2 hover:bg-transparent"
                      onClick={() => setShowPassword(!showPassword)}
                      disabled={isLoading}
                    >
                      {showPassword ? (
                        <EyeOff className="h-4 w-4 text-capvest-gray" />
                      ) : (
                        <Eye className="h-4 w-4 text-capvest-gray" />
                      )}
                    </Button>
                  </div>
                  {errors.password && (
                    <p className="text-sm text-red-500">{errors.password}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="licenseType">License Type</Label>
                  <Select
                    value={formData.licenseType}
                    onValueChange={(value) => handleInputChange('licenseType', value)}
                    disabled={isLoading}
                  >
                    <SelectTrigger className={cn(errors.licenseType && 'border-red-500')}>
                      <SelectValue placeholder="Select license type" />
                    </SelectTrigger>
                    <SelectContent>
                      {safeLicenseTypes.map((license) => (
                        <SelectItem 
                          key={license.id} 
                          value={license.code}
                          disabled={!license.isActive}
                        >
                          {license.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  {errors.licenseType && (
                    <p className="text-sm text-red-500">{errors.licenseType}</p>
                  )}
                </div>
              </>
            )}

            {showMFA && (
              <div className="space-y-2">
                <Label htmlFor="mfaCode">MFA Code</Label>
                <Input
                  id="mfaCode"
                  type="text"
                  placeholder="Enter 6-digit code"
                  value={formData.mfaCode}
                  onChange={(e) => handleInputChange('mfaCode', e.target.value.replace(/\D/g, '').slice(0, 6))}
                  className={cn(errors.mfaCode && 'border-red-500', 'text-center text-lg tracking-widest')}
                  disabled={isLoading}
                  autoComplete="one-time-code"
                  autoFocus
                  maxLength={6}
                />
                {errors.mfaCode && (
                  <p className="text-sm text-red-500">{errors.mfaCode}</p>
                )}
                <p className="text-xs text-capvest-gray">
                  Please enter the 6-digit code from your authenticator app
                </p>
              </div>
            )}

            <div className="space-y-4">
              <Button type="submit" className="w-full" disabled={isLoading}>
                {isLoading ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Signing in...
                  </>
                ) : (
                  'Sign In'
                )}
              </Button>
              
              <div className="relative my-4">
                <div className="absolute inset-0 flex items-center">
                  <span className="w-full border-t" />
                </div>
                <div className="relative flex justify-center text-xs uppercase">
                  <span className="bg-background px-2 text-muted-foreground">
                    OR
                  </span>
                </div>
              </div>
              
              <div className="text-center text-sm">
                Don't have an account?{' '}
                <Link 
                  to="/register" 
                  className="font-medium text-primary hover:underline"
                  onClick={(e) => {
                    if (isLoading) {
                      e.preventDefault();
                    }
                  }}
                >
                  Create an account
                </Link>
              </div>
            </div>

            {showMFA && (
              <Button
                type="button"
                variant="ghost"
                className="w-full"
                onClick={() => {
                  setShowMFA(false);
                  setFormData(prev => ({ ...prev, mfaCode: '' }));
                  setErrors({});
                }}
                disabled={isLoading}
              >
                Back to Login
              </Button>
            )}
          </div>

          <div className="mt-6 text-center space-y-2">
            <p className="text-xs text-capvest-gray">
              Forgot your password?{' '}
              <a href="#" className="text-capvest-blue hover:underline">
                Reset Password
              </a>
            </p>
            <p className="text-xs text-capvest-gray">
              Need help?{' '}
              <a href="#" className="text-capvest-blue hover:underline">
                Contact Support
              </a>
            </p>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
